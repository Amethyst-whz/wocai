package wocai.powers;

import basemod.ReflectionHacks;
import com.megacrit.cardcrawl.actions.common.RemoveSpecificPowerAction;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.monsters.EnemyMoveInfo;

/** ApplyPowerAction handles Artifact before this effect can run. */
public class ChangeIntentPower extends DuelPower {
    public static final String POWER_ID = "wocai:ChangeIntent";

    public ChangeIntentPower(AbstractMonster target) {
        super(POWER_ID, target, -1, "confusion", PowerType.DEBUFF);
    }

    @Override public void onInitialApplication() {
        addToTop(new RemoveSpecificPowerAction(owner, owner, this));
        AbstractMonster enemy = (AbstractMonster) owner;
        if (enemy.isDeadOrEscaped() || !enemy.intent.name().startsWith("ATTACK")) return;
        EnemyMoveInfo original = ReflectionHacks.getPrivate(enemy, AbstractMonster.class, "move");
        if (original == null) return;
        String name = enemy.moveName;
        boolean rerolled = MoveTrials.find(enemy.moveHistory, original.nextMove, () -> {
            enemy.rollMove();
            EnemyMoveInfo next = ReflectionHacks.getPrivate(enemy, AbstractMonster.class, "move");
            return next != null && next.intent != null && !next.intent.name().startsWith("ATTACK");
        });
        if (!rerolled) {
            ReflectionHacks.setPrivate(enemy, AbstractMonster.class, "move", original);
            enemy.nextMove = original.nextMove;
            enemy.moveName = name;
        }
        enemy.createIntent();
    }
}
