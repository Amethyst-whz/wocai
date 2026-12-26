package wocai.powers;

import com.evacipated.cardcrawl.mod.stslib.damagemods.AbstractDamageModifier;
import com.evacipated.cardcrawl.mod.stslib.damagemods.BindingHelper;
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

import java.util.Collections;
import java.util.IdentityHashMap;

/** One block-piercing shot per marked enemy at the end of the player's turn. */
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
        // Only the exact card retrieved by Catch This, never another copy of its ID.
        public static SpireField<IdentityHashMap<AbstractCard, Integer>> retrieved = new SpireField<>(IdentityHashMap::new);
        public static SpireField<Boolean> scried = new SpireField<>(() -> false);
    }

    @SpirePatch(clz = AbstractPlayer.class, method = "preBattlePrep")
    public static class Reset {
        public static void Prefix(AbstractPlayer player) { clearHistory(player); }
    }

    private static void clearHistory(AbstractPlayer player) {
        History.scried.set(player, false);
        History.retrieved.get(player).clear();
    }

    public static void onCardUsed(AbstractPlayer player, AbstractCard card) {
        if (player == null) return;
        Integer bonus = History.retrieved.get(player).remove(card);
        if (bonus != null && !AbstractDungeon.getMonsters().areMonstersBasicallyDead()) {
            mark(player, AbstractDungeon.getMonsters().getRandomMonster(null, true, AbstractDungeon.cardRandomRng), bonus);
        }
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
            clearHistory(player);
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

    // Pierce only Block. Keep THORNS and the player source for damage caps and DanceHits.
    static final class AimShot extends AbstractDamageModifier {
        @Override public boolean ignoresBlock(AbstractCreature target) { return true; }
        @Override public AbstractDamageModifier makeCopy() { return new AimShot(); }
    }

    static DamageInfo shot(AbstractCreature player, int stacks) {
        return BindingHelper.makeInfo(Collections.singletonList(new AimShot()),
                player, stacks, DamageInfo.DamageType.THORNS);
    }

    private static class Volley extends AbstractGameAction {
        @Override public void update() {
            for (AbstractMonster enemy : AbstractDungeon.getMonsters().monsters) {
                AbstractPower aim = enemy.getPower(POWER_ID);
                if (aim == null || aim.amount <= 0 || enemy.isDeadOrEscaped() || enemy.halfDead) continue;
                aim.flash();
                addToTop(new RemoveSpecificPowerAction(enemy, AbstractDungeon.player, aim));
                addToTop(new DamageAction(enemy, shot(AbstractDungeon.player, aim.amount),
                        AttackEffect.SLASH_DIAGONAL));
            }
            isDone = true;
        }
    }
}
