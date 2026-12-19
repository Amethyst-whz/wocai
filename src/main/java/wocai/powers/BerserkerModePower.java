package wocai.powers;

import com.evacipated.cardcrawl.mod.stslib.powers.interfaces.OnReceivePowerPower;
import com.megacrit.cardcrawl.actions.common.RemoveSpecificPowerAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.powers.AbstractPower;
import com.megacrit.cardcrawl.powers.FrailPower;
import com.megacrit.cardcrawl.powers.WeakPower;
import com.megacrit.cardcrawl.stances.WrathStance;
import com.megacrit.cardcrawl.vfx.stance.StanceChangeParticleGenerator;
import wocai.block.HuaJinBlock;
import wocai.cards.OpeningStrike;
import wocai.cards.HeadOn;
import wocai.enums.YeLinEnums;

public class BerserkerModePower extends AbstractPower implements OnReceivePowerPower {
    public static final String POWER_ID = "wocai:BerserkerMode";
    private boolean settled;
    private WrathStance animation;

    public BerserkerModePower(AbstractCreature player) {
        owner = player;
        ID = POWER_ID;
        name = CardCrawlGame.languagePack.getPowerStrings(ID).NAME;
        amount = 1;
        type = PowerType.BUFF;
        loadRegion("berserk");
        updateDescription();
    }

    public static int level(AbstractCreature player) {
        AbstractPower power = player == null ? null : player.getPower(POWER_ID);
        return power == null ? 0 : power.amount;
    }

    private boolean showAura() {
        return !Settings.DISABLE_EFFECTS && owner == AbstractDungeon.player && !owner.isDead
                && !(AbstractDungeon.player.stance instanceof WrathStance);
    }

    @Override public void updateParticles() {
        if (!showAura()) return;
        if (animation == null) animation = new WrathStance();
        animation.updateAnimation();
    }

    @Override public void onInitialApplication() {
        if (showAura()) {
            AbstractDungeon.effectsQueue.add(new StanceChangeParticleGenerator(owner.hb.cX,
                    owner.hb.cY, WrathStance.STANCE_ID));
        }
        applyThresholds(0);
    }

    @Override public void stackPower(int stacks) {
        int before = amount;
        super.stackPower(stacks);
        amount = BerserkerRules.cap(amount);
        applyThresholds(before);
        updateDescription();
    }

    private void applyThresholds(int before) {
        if (BerserkerRules.canDeflect(before) && !BerserkerRules.canDeflect(amount)) {
            HuaJinBlock.stopDeflecting(owner);
        }
        for (AbstractPower power : owner.powers) {
            if (immune(power.ID)) addToTop(new RemoveSpecificPowerAction(owner, owner, power));
        }
    }

    @Override public boolean canPlayCard(AbstractCard card) {
        boolean special = card.hasTag(YeLinEnums.SPECIAL_FA_JIN);
        return (!special && !card.hasTag(YeLinEnums.FA_JIN)) || BerserkerRules.canRelease(amount, special);
    }

    private boolean immune(String id) {
        return (FrailPower.POWER_ID.equals(id) && BerserkerRules.immuneFrail(amount))
                || (WeakPower.POWER_ID.equals(id) && BerserkerRules.immuneWeak(amount));
    }

    @Override public boolean onReceivePower(AbstractPower power, AbstractCreature target, AbstractCreature source) {
        if (target != owner || !immune(power.ID)) return true;
        flash();
        return false;
    }

    @Override public float atDamageFinalGive(float damage, DamageInfo.DamageType type) {
        return type == DamageInfo.DamageType.NORMAL ? BerserkerRules.damage(damage, amount) : damage;
    }

    @Override public float atDamageFinalGive(float damage, DamageInfo.DamageType type, AbstractCard card) {
        // OpeningStrike's inherent modifier already priced the upcoming layer, including the first.
        return card instanceof OpeningStrike || card instanceof HeadOn ? damage : atDamageFinalGive(damage, type);
    }

    @Override public void onVictory() {
        if (settled) return;
        settled = true;
        int loss = Math.min(owner.maxHealth - 1, BerserkerRules.cost(amount));
        if (loss > 0) owner.decreaseMaxHealth(loss);
    }

    @Override public void updateDescription() {
        String[] text = CardCrawlGame.languagePack.getPowerStrings(POWER_ID).DESCRIPTIONS;
        description = text[0] + amount + text[1] + BerserkerRules.bonus(amount) + text[2]
                + text[amount >= 3 ? 5 : amount == 2 ? 4 : 3]
                + (amount >= 3 ? text[6] + BerserkerRules.cost(amount) + text[7] : "");
    }
}
