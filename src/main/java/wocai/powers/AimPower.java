package wocai.powers;

import com.evacipated.cardcrawl.modthespire.lib.SpireField;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.DamageAction;
import com.megacrit.cardcrawl.actions.utility.ScryAction;
import com.megacrit.cardcrawl.actions.common.RemoveSpecificPowerAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.AbstractPower;

/** One blockable shot per marked enemy at the end of the player's turn. */
public class AimPower extends DuelPower {
    public static final String POWER_ID = "wocai:Aim";

    public AimPower(AbstractMonster target, int stacks) {
        super(POWER_ID, target, stacks, "lockon", PowerType.DEBUFF);
    }

    public static void mark(AbstractPlayer player, AbstractMonster enemy, int stacks) {
        if (enemy == null || enemy.isDeadOrEscaped() || enemy.halfDead) return;
        AbstractDungeon.actionManager.addToBottom(
                new ApplyPowerAction(enemy, player, new AimPower(enemy, stacks), stacks));
    }

    public static void markAll(AbstractPlayer player, int stacks) {
        for (AbstractMonster enemy : AbstractDungeon.getMonsters().monsters) mark(player, enemy, stacks);
    }

    // Track the actual vanilla scry action, including scries before Eagle Eye was played.
    @SpirePatch(clz = AbstractPlayer.class, method = SpirePatch.CLASS)
    public static class History {
        public static SpireField<Boolean> scried = new SpireField<>(() -> false);
    }

    @SpirePatch(clz = AbstractPlayer.class, method = "preBattlePrep")
    public static class Reset {
        public static void Prefix(AbstractPlayer player) { History.scried.set(player, false); }
    }

    @SpirePatch(clz = ScryAction.class, method = "update")
    public static class Scry {
        public static void Prefix() { History.scried.set(AbstractDungeon.player, true); }
    }

    @SpirePatch(clz = AbstractCreature.class, method = "applyEndOfTurnTriggers")
    public static class Shoot {
        public static void Postfix(AbstractCreature creature) {
            if (creature != AbstractDungeon.player) return;
            AbstractPlayer player = AbstractDungeon.player;
            boolean scried = History.scried.get(player);
            History.scried.set(player, false);
            EagleEyePower eye = (EagleEyePower) player.getPower(EagleEyePower.POWER_ID);
            if (eye != null) {
                boolean attacked = AbstractDungeon.actionManager.cardsPlayedThisTurn.stream()
                        .anyMatch(card -> card.type == AbstractCard.CardType.ATTACK);
                eye.aim(player, attacked, scried);
            } else if (AbstractDungeon.getMonsters().monsters.stream().noneMatch(m -> m.hasPower(POWER_ID))) {
                return;
            }
            // Read stacks after ApplyPowerAction, so Artifact and stacking resolve before damage.
            AbstractDungeon.actionManager.addToBottom(new Volley());
        }
    }

    private static class Volley extends AbstractGameAction {
        @Override public void update() {
            for (AbstractMonster enemy : AbstractDungeon.getMonsters().monsters) {
                AbstractPower aim = enemy.getPower(POWER_ID);
                if (aim == null || aim.amount <= 0 || enemy.isDeadOrEscaped() || enemy.halfDead) continue;
                aim.flash();
                addToTop(new RemoveSpecificPowerAction(enemy, AbstractDungeon.player, aim));
                addToTop(new DamageAction(enemy, new DamageInfo(AbstractDungeon.player, aim.amount,
                        DamageInfo.DamageType.THORNS), AttackEffect.SLASH_DIAGONAL));
            }
            isDone = true;
        }
    }
}
