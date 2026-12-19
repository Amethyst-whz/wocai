package wocai.cards;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.patcher.PostfixPatchInfo;
import com.evacipated.cardcrawl.modthespire.patcher.PrefixPatchInfo;
import javassist.CtClass;
import javassist.ClassPool;
import javassist.CtMethod;
import javassist.expr.ExprEditor;
import javassist.expr.MethodCall;
import wocai.block.RetainHuaJin;
import wocai.block.HuaJinBlock;
import com.evacipated.cardcrawl.modthespire.lib.SpireInsertPatch;
import com.evacipated.cardcrawl.modthespire.patcher.InsertPatchInfo;
import java.util.Collections;

/** Exercise MTS field capture and both vanilla block-loss call sites against the installed jars. */
public class DuelPatchChecks {
    public static void main(String[] args) throws Exception {
        ClassPool pool = ClassPool.getDefault();
        for (Class<?> patch : new Class<?>[]{FaJinBadge.Card.class, FaJinBadge.Popup.class}) {
            SpirePatch spec = patch.getAnnotation(SpirePatch.class);
            CtMethod target = pool.get(spec.clz().getName()).getDeclaredMethod(spec.method());
            CtMethod hook = pool.get(patch.getName()).getDeclaredMethod("Postfix");
            PostfixPatchInfo info = new PostfixPatchInfo(target, hook);
            info.setSpirePatch(spec);
            info.doPatch();
            target.getDeclaringClass().toBytecode();
            System.out.println("Patched " + target.getLongName());
        }
        SpirePatch record = HuaJinBlock.AttackLoss.class.getAnnotation(SpirePatch.class);
        CtClass player = pool.get(record.clz().getName());
        CtMethod damage = player.getDeclaredMethod(record.method(),
                new CtClass[]{pool.get(record.paramtypez()[0].getName())});
        CtMethod hook = pool.get(HuaJinBlock.AttackLoss.class.getName()).getDeclaredMethod("Insert");
        SpireInsertPatch insert = (SpireInsertPatch) hook.getAnnotation(SpireInsertPatch.class);
        int[] lines = insert.locator().newInstance().Locate(damage);
        if (lines.length != 1) throw new AssertionError("ambiguous attack loss hook");
        InsertPatchInfo capture = new InsertPatchInfo(insert,
                Collections.singletonList(new InsertPatchInfo.LineNumberAndPatchType(lines[0])), damage, hook);
        capture.setSpirePatch(record);
        capture.doPatch();
        player.toBytecode();
        System.out.println("Patched final attack loss at line " + lines[0]);

        SpirePatch kill = HumanShield.LastKill.class.getAnnotation(SpirePatch.class);
        CtMethod die = pool.get(kill.clz().getName()).getDeclaredMethod(kill.method(),
                new CtClass[]{CtClass.booleanType});
        CtMethod prefix = pool.get(HumanShield.LastKill.class.getName()).getDeclaredMethod("Prefix");
        PrefixPatchInfo death = new PrefixPatchInfo(die, prefix);
        death.setSpirePatch(kill);
        death.doPatch();
        die.getDeclaringClass().toBytecode();
        System.out.println("Patched " + die.getLongName());

        SpirePatch spec = RetainHuaJin.class.getAnnotation(SpirePatch.class);
        CtMethod turn = pool.get(spec.clz().getName()).getDeclaredMethod(spec.method());
        turn.instrument(RetainHuaJin.Instrument());
        int[] count = {0};
        turn.instrument(new ExprEditor() {
            @Override public void edit(MethodCall call) {
                if (call.getClassName().equals(RetainHuaJin.class.getName())
                        && call.getMethodName().equals("retain")) count[0]++;
            }
        });
        if (count[0] != 2) throw new AssertionError("turn loss hooks " + count[0]);
        turn.getDeclaringClass().toBytecode();
        System.out.println("Patched ordinary and Calipers block loss");
    }
}
