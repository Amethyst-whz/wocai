package wocai.cards;

import com.evacipated.cardcrawl.modthespire.lib.SpireInsertPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.patcher.InsertPatchInfo;
import java.util.Collections;
import javassist.ClassPool;
import javassist.CtMethod;
import javassist.expr.ExprEditor;
import javassist.expr.FieldAccess;

public class DanceChecks {
    static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }

    public static void main(String[] args) throws Exception {
        DanceHits hits = new DanceHits();
        check(!hits.record(true, 0) && !hits.record(false, 5), "blocked / non-player");
        check(hits.bonus(2) == 0, "initial");
        for (int i = 0; i < 3; i++) hits.record(true, 5);
        hits.record(true, 3);
        check(9 + hits.bonus(2) == 17 && 12 + hits.bonus(3) == 24, "3 hits and partner");
        check(hits.bonus(2) == 8, "preview does not spend");
        hits.record(true, 17);
        check(hits.bonus(2) == 10 && hits.bonus(3) == 15, "second copy retains hits");
        for (int i = 0; i < 12; i++) hits.record(true, 1);
        check(hits.bonus(3) == 51, "next turn retains all hits");
        check(new DanceHits().bonus(3) == 0, "new battle starts empty");

        ClassPool pool = ClassPool.getDefault();
        SpirePatch spec = FlyingDance.Damage.class.getAnnotation(SpirePatch.class);
        CtMethod original = pool.get(spec.clz().getName()).getDeclaredMethod(spec.method());
        CtMethod hook = pool.get(FlyingDance.Damage.class.getName()).getDeclaredMethod("Insert");
        SpireInsertPatch insert = FlyingDance.Damage.class.getDeclaredMethod("Insert",
                com.megacrit.cardcrawl.monsters.AbstractMonster.class,
                com.megacrit.cardcrawl.cards.DamageInfo.class).getAnnotation(SpireInsertPatch.class);
        int[] lines = insert.locator().newInstance().Locate(original);
        check(lines.length == 1, "one damage record per call");
        final int[] lastWrite = {-1};
        original.instrument(new ExprEditor() {
            @Override public void edit(FieldAccess field) {
                if (field.isWriter() && "lastDamageTaken".equals(field.getFieldName())) lastWrite[0] = field.getLineNumber();
            }
        });
        check(lastWrite[0] > 0 && lines[0] > lastWrite[0], "final damage before recording");
        InsertPatchInfo patch = new InsertPatchInfo(insert,
                Collections.singletonList(new InsertPatchInfo.LineNumberAndPatchType(lines[0])), original, hook);
        patch.setSpirePatch(spec);
        patch.doPatch();
        original.getDeclaringClass().toBytecode();
        System.out.println("Dance counter and damage hook passed at line " + lines[0]);
    }
}
