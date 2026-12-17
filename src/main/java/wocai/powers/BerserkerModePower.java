package wocai.powers;

import com.evacipated.cardcrawl.mod.stslib.powers.interfaces.OnReceivePowerPower;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.RemoveSpecificPowerAction;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.powers.*;

import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.stances.WrathStance;
import com.megacrit.cardcrawl.vfx.stance.StanceChangeParticleGenerator;
import java.util.Arrays;
import java.util.List;

public class BerserkerModePower extends AbstractPower implements OnReceivePowerPower {
    public static final String POWER_ID = "wocai:BerserkerMode";
    private static final List<String> IMMUNITIES = Arrays.asList(
            WeakPower.POWER_ID, VulnerablePower.POWER_ID, FrailPower.POWER_ID);
    private final int costPerStack;
    private boolean settled;
    private WrathStance animation;

    // Only the first active copy drives visuals. Never change the player's stance.
    private boolean showAura() {
        if (Settings.DISABLE_EFFECTS || owner != AbstractDungeon.player || owner.isDead
                || AbstractDungeon.player.stance instanceof WrathStance) return false;
        for (AbstractPower power : owner.powers) {
            if (power instanceof BerserkerModePower) return power == this;
        }
        return false;
    }

    @Override public void updateParticles() {
        if (!showAura()) return;
        if (animation == null) animation = new WrathStance();
        animation.updateAnimation();
    }

    public BerserkerModePower(AbstractCreature player, int maxHpCost) {
        owner = player;
        // Keep upgraded and normal copies separate so a mixed stack pays the right cost.
        ID = POWER_ID + ":" + maxHpCost;
        name = CardCrawlGame.languagePack.getPowerStrings(POWER_ID).NAME;
        costPerStack = maxHpCost;
        amount = 1;
        type = PowerType.BUFF;
        loadRegion("berserk");
        updateDescription();
    }

    @Override public void onInitialApplication() {
        if (showAura()) {
            AbstractDungeon.effectsQueue.add(new StanceChangeParticleGenerator(
                    owner.hb.cX, owner.hb.cY, WrathStance.STANCE_ID));
        }
        for (String id : IMMUNITIES) {
            if (owner.hasPower(id)) addToTop(new RemoveSpecificPowerAction(owner, owner, id));
        }
    }

    @Override
    public boolean onReceivePower(AbstractPower power, AbstractCreature target, AbstractCreature source) {
        if (target != owner || !IMMUNITIES.contains(power.ID)) return true;
        flash();
        return false;
    }

    @Override public void atEndOfTurn(boolean isPlayer) {
        if (!isPlayer) return;
        flash();
        addToBot(new ApplyPowerAction(owner, owner, new StrengthPower(owner, amount), amount));
    }

    @Override public void onVictory() {
        if (!settled) {
            settled = true;
            owner.decreaseMaxHealth(costPerStack * amount);
        }
    }

    @Override public void updateDescription() {
        String[] text = CardCrawlGame.languagePack.getPowerStrings(POWER_ID).DESCRIPTIONS;
        description = text[0] + amount + text[1] + costPerStack * amount + text[2];
    }
}
