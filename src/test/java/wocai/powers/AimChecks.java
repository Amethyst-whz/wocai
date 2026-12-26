package wocai.powers;

import com.megacrit.cardcrawl.cards.DamageInfo;
import javassist.ClassPool;
import javassist.expr.ExprEditor;
import javassist.expr.MethodCall;
import javassist.expr.NewExpr;
import wocai.cards.FaJinAttack;
import wocai.cards.OpeningStrike;

public final class AimChecks {
    public static void main(String[] args) throws Exception {
        if (FaJinAttack.class.isAssignableFrom(OpeningStrike.class))
            throw new AssertionError("the starter must not spend Fa Jin");

        AimPower.AimShot pierce = new AimPower.AimShot();
        if (!pierce.ignoresBlock(null) || !pierce.makeCopy().ignoresBlock(null))
            throw new AssertionError("each shot must bypass Block");
        // The unpatched game JAR lacks the injected DamageInfo fields. Verify the real
        // factory output and that the volley binds the modifier through StSLib.
        for (int stacks : new int[]{1, 12, 36, 48}) {
            DamageInfo hit = AimPower.shot(null, stacks);
            if (hit.type != DamageInfo.DamageType.THORNS || hit.output != stacks)
                throw new AssertionError("wrong shot type or value " + stacks);
        }
        ClassPool pool = ClassPool.getDefault();
        final int[] calls = new int[3];
        ExprEditor track = new ExprEditor() {
            @Override public void edit(NewExpr expr) {
                if (expr.getClassName().equals(AimPower.AimShot.class.getName())) calls[0]++;
            }
            @Override public void edit(MethodCall call) {
                if (call.getMethodName().equals("makeInfo")) calls[1]++;
                if (call.getClassName().equals(AimPower.class.getName())
                        && call.getMethodName().equals("shot")) calls[2]++;
            }
        };
        pool.get(AimPower.class.getName()).getDeclaredMethod("shot").instrument(track);
        pool.get(AimPower.class.getName() + "$Volley").getDeclaredMethod("update").instrument(track);
        for (int count : calls) if (count != 1) throw new AssertionError("missing or duplicate piercing shot");
        System.out.println("Opening Strike and piercing Aim shots passed");
    }
}
