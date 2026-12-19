package wocai.block;

import com.evacipated.cardcrawl.modthespire.lib.SpireField;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.GainBlockAction;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.AbstractPower;
import com.megacrit.cardcrawl.powers.DrawCardNextTurnPower;
import wocai.powers.FaJinCountPower;
import wocai.powers.HuaJinPower;
import wocai.powers.BerserkerModePower;
import wocai.powers.BerserkerRules;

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

    public static int remaining(AbstractCreature creature) {
        HuaJinCounter counter = history(creature);
        return counter == null ? 0 : counter.remaining();
    }

    // Entering level two revokes the mark, not block or an already earned draw.
    public static void stopDeflecting(AbstractCreature creature) {
        HuaJinCounter counter = history(creature);
        if (counter == null) return;
        counter.spend(counter.remaining());
        AbstractPower power = creature.getPower(HuaJinPower.POWER_ID);
        if (power instanceof HuaJinPower) ((HuaJinPower) power).refreshAfterLoss();
    }

    private final boolean grantsDraw;

    public HuaJinBlock(AbstractPlayer target, int amount, boolean grantsDraw) {
        super(target, target, amount);
        this.grantsDraw = grantsDraw;
    }

    @Override public void update() {
        int before = target.currentBlock;
        super.update();
        int gained = target.currentBlock - before;
        if (gained <= 0 || !BerserkerRules.canDeflect(BerserkerModePower.level(target))) return;

        HuaJinCounter counter = history(target);
        if (counter == null) {
            counter = new HuaJinCounter();
            Fields.history.set(target, counter);
        }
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
            boolean draw = counter.finishHit();
            AbstractPower power = creature.getPower(HuaJinPower.POWER_ID);
            if (power != null) {
                power.updateDescription();
                if (draw) power.flash();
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
            AbstractPower shield = creature.getPower(HuaJinPower.POWER_ID);
            if (shield != null) shield.updateDescription();
            if (points > 0) {
                AbstractDungeon.actionManager.addToBottom(new ApplyPowerAction(creature, creature,
                        new FaJinCountPower(creature, points), points));
            }
        }
    }
}
