package wocai.block;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.megacrit.cardcrawl.actions.common.GainBlockAction;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.AbstractPower;
import wocai.powers.HuaJinPower;

/** Tag actual vanilla block gained, without creating a second stacked shield widget. */
public class HuaJinBlock extends GainBlockAction {
    public HuaJinBlock(AbstractCreature target, int amount) {
        super(target, target, amount);
    }

    private static HuaJinPower tracker(AbstractCreature target) {
        if (!target.isPlayer) return null;
        AbstractPower power = target.getPower(HuaJinPower.POWER_ID);
        return power instanceof HuaJinPower ? (HuaJinPower) power : null;
    }

    @Override public void update() {
        int before = target.currentBlock;
        super.update();
        int gained = target.currentBlock - before;
        HuaJinPower power = tracker(target);
        if (power != null && gained > 0) power.gain(gained);
    }

    // Each hit passes through decrementBlock, including fully blocked hits.
    @SpirePatch(clz = AbstractCreature.class, method = "decrementBlock",
            paramtypez = {DamageInfo.class, int.class})
    public static class Hit {
        public static void Prefix(AbstractCreature creature, DamageInfo info, int damage) {
            HuaJinPower power = tracker(creature);
            if (power != null) {
                boolean attack = info.type == DamageInfo.DamageType.NORMAL && info.owner instanceof AbstractMonster;
                power.beginHit(attack ? damage : 0);
            }
        }

        public static int Postfix(int result, AbstractCreature creature, DamageInfo info, int damage) {
            HuaJinPower power = tracker(creature);
            if (power != null) power.finishHit();
            return result;
        }
    }

    // All vanilla block loss overloads delegate here, including turn-start loss.
    @SpirePatch(clz = AbstractCreature.class, method = "loseBlock",
            paramtypez = {int.class, boolean.class})
    public static class Loss {
        public static void Postfix(AbstractCreature creature, int amount, boolean animate) {
            HuaJinPower power = tracker(creature);
            if (power != null) power.spend(amount);
        }
    }
}
