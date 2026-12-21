package wocai.cards;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.patcher.PostfixPatchInfo;
import com.evacipated.cardcrawl.modthespire.patcher.PrefixPatchInfo;
import javassist.ClassPool;
import javassist.CtClass;
import javassist.CtMethod;
import javassist.expr.ExprEditor;
import javassist.expr.MethodCall;
import wocai.powers.AimPower;

import java.util.ArrayList;
import java.util.List;

/** Compile turn hooks against the local game and verify Stock Up can read pre-clear Block. */
public class ShuShaChecks {
    private static void patch(ClassPool pool, Class<?> hook, boolean before) throws Exception {
        SpirePatch spec = hook.getAnnotation(SpirePatch.class);
        CtClass owner = pool.get(spec.clz().getName());
        CtMethod method = owner.getDeclaredMethod(spec.method());
        CtMethod body = pool.get(hook.getName()).getDeclaredMethod(before ? "Prefix" : "Postfix");
        if (before) {
            PrefixPatchInfo info = new PrefixPatchInfo(method, body);
            info.setSpirePatch(spec);
            info.doPatch();
        } else {
            PostfixPatchInfo info = new PostfixPatchInfo(method, body);
            info.setSpirePatch(spec);
            info.doPatch();
        }
        owner.toBytecode();
        owner.defrost();
    }

    public static void main(String[] args) throws Exception {
        ClassPool pool = ClassPool.getDefault();

        patch(pool, AimPower.Reset.class, true);
        patch(pool, AimPower.Scry.class, true);
        patch(pool, AimPower.Shoot.class, false);
        List<String> order = new ArrayList<>();
        pool.get("com.megacrit.cardcrawl.actions.GameActionManager")
                .getDeclaredMethod("getNextAction").instrument(new ExprEditor() {
            @Override public void edit(MethodCall call) {
                if (call.getMethodName().equals("applyStartOfTurnPowers")
                        || call.getMethodName().equals("loseBlock")) order.add(call.getMethodName());
            }
        });
        if (order.size() < 2 || !order.get(0).equals("applyStartOfTurnPowers") || !order.contains("loseBlock"))
            throw new AssertionError(order);
        System.out.println("Aim hooks and pre-clear Block order passed");
    }
}
