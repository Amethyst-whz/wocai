package wocai.cards;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.patcher.PostfixPatchInfo;
import javassist.ClassPool;
import javassist.CtMethod;
import javassist.expr.ExprEditor;
import javassist.expr.MethodCall;
import wocai.block.RetainHuaJin;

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
