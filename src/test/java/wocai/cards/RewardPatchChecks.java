package wocai.cards;

import com.evacipated.cardcrawl.modthespire.lib.SpireInsertPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.patcher.InsertPatchInfo;
import javassist.ClassPool;
import javassist.CtMethod;
import java.util.Collections;

/** Compile the three insertion points in memory against the installed game, without booting it. */
public class RewardPatchChecks {
    public static void main(String[] args) throws Exception {
        ClassPool pool = ClassPool.getDefault();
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
