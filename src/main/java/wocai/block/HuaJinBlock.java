package wocai.block;

import com.evacipated.cardcrawl.modthespire.lib.LineFinder;
import com.evacipated.cardcrawl.modthespire.lib.Matcher;
import com.evacipated.cardcrawl.modthespire.lib.SpireField;
import com.evacipated.cardcrawl.modthespire.lib.SpireInsertLocator;
import com.evacipated.cardcrawl.modthespire.lib.SpireInsertPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.megacrit.cardcrawl.actions.GameActionManager;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.GainBlockAction;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.AbstractPower;
import com.megacrit.cardcrawl.powers.DrawCardNextTurnPower;
import javassist.CtBehavior;
import wocai.powers.BerserkerModePower;
import wocai.powers.DiversionPower;
import wocai.powers.FaJinCountPower;
import wocai.powers.HuaJinPower;
import wocai.powers.RoundTenPower;
import wocai.powers.SparringPower;

/** Tag actual vanilla block gained. Turn history outlives the visible block power. */
public class HuaJinBlock extends GainBlockAction {
    @SpirePatch(clz = AbstractPlayer.class, method = SpirePatch.CLASS)
    public static class Fields {
        public static SpireField<HuaJinCounter> history = new SpireField<>(() -> null);
    }

    @SpirePatch(clz = AbstractPlayer.class, method = "preBattlePrep")
    public static class Reset {
        public static void Prefix(AbstractPlayer player) {
            Fields.history.set(player, null);
        }
    }

    private static HuaJinCounter history(AbstractCreature creature) {
        return creature instanceof AbstractPlayer ? Fields.history.get(creature) : null;
    }

    private static HuaJinCounter ensureHistory(AbstractCreature player) {
        HuaJinCounter counter = history(player);
        if (counter == null) {
            counter = new HuaJinCounter();
            Fields.history.set(player, counter);
        }
        return counter;
    }

    public static int previousAttackLoss(AbstractPlayer player) {
        HuaJinCounter counter = history(player);
        return counter == null ? 0 : counter.previousLoss();
    }

    // Observe the final loss after Block, Buffer, Nameless Bullet and onLoseHp.
    @SpirePatch(clz = AbstractPlayer.class, method = "damage", paramtypez = {DamageInfo.class})
    public static class AttackLoss {
        @SpireInsertPatch(locator = DamageRecord.class, localvars = {"damageAmount"})
        public static void Insert(AbstractPlayer player, DamageInfo info, int damageAmount) {
            if (damageAmount <= 0 || info.type != DamageInfo.DamageType.NORMAL
                    || !(info.owner instanceof AbstractMonster) || AbstractDungeon.actionManager == null
                    || !AbstractDungeon.actionManager.turnHasEnded) return;
            ensureHistory(player).recordAttackLoss(Math.min(player.currentHealth, damageAmount));
        }
    }

    public static class DamageRecord extends SpireInsertLocator {
        @Override public int[] Locate(CtBehavior method) throws Exception {
            return LineFinder.findInOrder(method,
                    new Matcher.FieldAccessMatcher(GameActionManager.class, "damageReceivedThisTurn"));
        }
    }

    public static int remaining(AbstractCreature creature) {
        HuaJinCounter counter = history(creature);
        return counter == null ? 0 : counter.remaining();
    }

    public static void armRetreat(AbstractPlayer player) {
        if (!BerserkerModePower.uncontrolled(player))
            ensureHistory(player).armRetreat();
    }

    // Entering ordinary Berserker mode revokes the mark, not block or an already earned draw.
    public static void stopDeflecting(AbstractCreature creature) {
        HuaJinCounter counter = history(creature);
        if (counter == null) return;
        counter.stopRetreat();
        counter.spend(counter.remaining());
        AbstractPower power = creature.getPower(HuaJinPower.POWER_ID);
        if (power instanceof HuaJinPower) ((HuaJinPower) power).refreshAfterLoss();
    }

    private final boolean grantsDraw;
    private boolean started;

    public HuaJinBlock(AbstractPlayer target, int amount, boolean grantsDraw) {
        super(target, target, amount);
        this.grantsDraw = grantsDraw;
    }

    @Override public void update() {
        if (!started && amount > 0 && !BerserkerModePower.uncontrolled(target)) {
            amount += SparringPower.bonus(target);
        }
        started = true;
        int before = target.currentBlock;
        super.update();
        int gained = target.currentBlock - before;
        if (gained <= 0 || BerserkerModePower.uncontrolled(target)) return;

        HuaJinCounter counter = ensureHistory(target);
        SparringPower.afterGain(target);
        if (grantsDraw) counter.armDraw();
        counter.gain(gained);
        AbstractPower power = target.getPower(HuaJinPower.POWER_ID);
        if (power == null) {
            addToTop(new ApplyPowerAction(target, target, new HuaJinPower(target, counter), gained));
        } else {
            power.updateDescription();
        }
    }

    @SpirePatch(clz = AbstractCreature.class, method = "decrementBlock",
            paramtypez = {DamageInfo.class, int.class})
    public static class Hit {
        public static void Prefix(AbstractCreature creature, DamageInfo info, int damage) {
            HuaJinCounter counter = history(creature);
            if (counter == null) return;
            boolean attack = info.type == DamageInfo.DamageType.NORMAL && info.owner instanceof AbstractMonster;
            counter.beginHit(attack ? damage : 0);
        }

        public static int Postfix(int result, AbstractCreature creature, DamageInfo info, int damage) {
            HuaJinCounter counter = history(creature);
            if (counter == null) return result;
            int beforeHit = counter.current();
            int earned = counter.earned();
            boolean draw = counter.finishHit();
            DiversionPower.redirect(creature, info.owner, counter.earned() - earned);
            int bonus = counter.retreatBonus(beforeHit);
            if (bonus > 0) {
                // Restore before the next hit, even for monsters dealing several hits in one action.
                // Only the actual block gain is marked, and none of it counts toward this hit.
                int before = creature.currentBlock;
                creature.addBlock(bonus + SparringPower.bonus(creature));
                if (creature.currentBlock > before) SparringPower.afterGain(creature);
                counter.gain(creature.currentBlock - before);
            }
            AbstractPower power = creature.getPower(HuaJinPower.POWER_ID);
            if (power != null) {
                power.updateDescription();
                if (draw || bonus > 0) power.flash();
            }
            if (draw) {
                AbstractDungeon.actionManager.addToBottom(new ApplyPowerAction(creature, creature,
                        new DrawCardNextTurnPower(creature, 1), 1));
            }
            return result;
        }
    }

    @SpirePatch(clz = AbstractCreature.class, method = "loseBlock",
            paramtypez = {int.class, boolean.class})
    public static class Loss {
        public static void Postfix(AbstractCreature creature, int amount, boolean animate) {
            HuaJinCounter counter = history(creature);
            if (counter == null || counter.clearingOrdinary || counter.remaining() == 0) return;
            counter.spend(amount);
            AbstractPower power = creature.getPower(HuaJinPower.POWER_ID);
            if (power instanceof HuaJinPower) ((HuaJinPower) power).refreshAfterLoss();
        }
    }

    // Even if the last hit used all marked block, its success must roll over.
    @SpirePatch(clz = AbstractCreature.class, method = "applyStartOfTurnPowers")
    public static class Rollover {
        public static void Postfix(AbstractCreature creature) {
            HuaJinCounter counter = history(creature);
            if (counter == null) return;
            int points = counter.nextTurn();
            // Power start callbacks run before this postfix and would see stale loss.
            if (counter.previousLoss() > 0) {
                BerserkerModePower.afterAttackLoss(creature);
                RoundTenPower.afterAttackLoss(creature);
            }
            AbstractPower shield = creature.getPower(HuaJinPower.POWER_ID);
            if (shield != null) shield.updateDescription();
            if (points > 0) {
                AbstractDungeon.actionManager.addToBottom(new ApplyPowerAction(creature, creature,
                        new FaJinCountPower(creature, points), points));
            }
        }
    }
}
