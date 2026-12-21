package wocai.powers;

import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.powers.AbstractPower;
import com.megacrit.cardcrawl.powers.LoseStrengthPower;
import com.megacrit.cardcrawl.powers.StrengthPower;
import com.megacrit.cardcrawl.stances.WrathStance;
import com.megacrit.cardcrawl.vfx.stance.StanceChangeParticleGenerator;
import wocai.block.HuaJinBlock;

public class BerserkerModePower extends AbstractPower {
    public static final String POWER_ID = "wocai:BerserkerMode";
    private WrathStance animation;

    public BerserkerModePower(AbstractCreature player) {
        owner = player;
        ID = POWER_ID;
        name = CardCrawlGame.languagePack.getPowerStrings(ID).NAME;
        amount = -1;
        type = PowerType.BUFF;
        loadRegion("berserk");
        updateDescription();
    }

    public static boolean active(AbstractCreature player) {
        return player != null && player.hasPower(POWER_ID);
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
        HuaJinBlock.stopDeflecting(owner);
    }

    @Override public void stackPower(int ignored) {}

    /** Called once when the previous enemy turn's actual HP loss is rolled over. */
    public static void afterAttackLoss(AbstractCreature player) {
        AbstractPower mode = player.getPower(POWER_ID);
        if (mode == null) return;
        mode.flash();
        AbstractDungeon.actionManager.addToBottom(new ApplyPowerAction(player, player, new StrengthPower(player, 1), 1));
        AbstractDungeon.actionManager.addToBottom(new ApplyPowerAction(player, player, new LoseStrengthPower(player, 1), 1));
    }

    @Override public float atDamageFinalGive(float damage, DamageInfo.DamageType type, AbstractCard card) {
        if (card == null || card.type != AbstractCard.CardType.ATTACK || type != DamageInfo.DamageType.NORMAL)
            return damage;
        return BerserkerRules.damage(damage, owner.currentHealth, owner.maxHealth);
    }

    @Override public void updateDescription() {
        description = CardCrawlGame.languagePack.getPowerStrings(POWER_ID).DESCRIPTIONS[0];
    }
}
