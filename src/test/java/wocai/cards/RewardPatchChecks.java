package wocai.cards;

import com.evacipated.cardcrawl.modthespire.lib.SpireInsertPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.patcher.InsertPatchInfo;
import com.evacipated.cardcrawl.modthespire.patcher.PostfixPatchInfo;
import javassist.ClassPool;
import javassist.CtClass;
import javassist.CtMethod;
import java.util.Collections;

/** Compile the reward and save compatibility patches in memory without booting the game. */
public class RewardPatchChecks {
    public static void main(String[] args) throws Exception {
        ClassPool pool = ClassPool.getDefault();
        SpirePatch legacy = LegacyCaiCaiCards.class.getAnnotation(SpirePatch.class);
        CtClass library = pool.get(legacy.clz().getName());
        CtMethod lookup = library.getDeclaredMethod(legacy.method(),
                new CtClass[]{pool.get(legacy.paramtypez()[0].getName())});
        CtMethod postfix = pool.get(LegacyCaiCaiCards.class.getName()).getDeclaredMethod("Postfix");
        PostfixPatchInfo restore = new PostfixPatchInfo(lookup, postfix);
        restore.setSpirePatch(legacy);
        restore.doPatch();
        library.toBytecode();
        if (LegacyCaiCaiCards.Postfix(null, "wocai:Unknown") != null
                || LegacyCaiCaiCards.Postfix(null, null) != null)
            throw new AssertionError("unrelated card lookup");
        System.out.println("Patched " + lookup.getLongName());

        for (Class<?> patch : new Class<?>[]{YeLinRewards.CombatChoices.class,
                YeLinRewards.NeowChoices.class, YeLinRewards.LibraryChoices.class}) {
            SpirePatch spec = patch.getAnnotation(SpirePatch.class);
            CtMethod target = pool.get(spec.clz().getName()).getDeclaredMethod(spec.method());
            CtMethod hook = pool.get(patch.getName()).getDeclaredMethod("Insert");
            SpireInsertPatch insert = (SpireInsertPatch)hook.getAnnotation(SpireInsertPatch.class);
            int[] lines = insert.locator().newInstance().Locate(target);
            if (lines.length != 1) throw new AssertionError(patch.getName());
            InsertPatchInfo info = new InsertPatchInfo(insert,
                    Collections.singletonList(new InsertPatchInfo.LineNumberAndPatchType(lines[0])),
                    target, hook);
            info.setSpirePatch(spec);
            info.doPatch();
            target.getDeclaringClass().toBytecode();
            System.out.println("Patched " + target.getLongName() + " at line " + lines[0]);
        }
    }
}
