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
    public static final String CLEAR_ID = "wocai:ClearBerserker";
    public static final String TRUE_ID = "wocai:TrueBerserker";
    private final BerserkerRules.Mode mode;
    private WrathStance animation;

    public BerserkerModePower(AbstractCreature player) {
        this(player, BerserkerRules.Mode.ORDINARY);
    }

    public BerserkerModePower(AbstractCreature player, BerserkerRules.Mode mode) {
        this.mode = mode;
        owner = player;
        ID = mode == BerserkerRules.Mode.TRUE ? TRUE_ID :
                mode == BerserkerRules.Mode.CLEAR ? CLEAR_ID : POWER_ID;
        name = CardCrawlGame.languagePack.getPowerStrings(ID).NAME;
        amount = -1;
        type = PowerType.BUFF;
        loadRegion("berserk");
        updateDescription();
    }

    public static boolean active(AbstractCreature player) {
        return player != null && (player.hasPower(POWER_ID) || player.hasPower(CLEAR_ID) || player.hasPower(TRUE_ID));
    }

    /** Only the original trance trades technique for pain tolerance. */
    public static boolean uncontrolled(AbstractCreature player) {
        return player != null && player.hasPower(POWER_ID) && !player.hasPower(TRUE_ID);
    }

    private boolean suppressed() {
        return mode != BerserkerRules.Mode.TRUE && owner.hasPower(TRUE_ID);
    }

    private boolean showAura() {
        return !suppressed() && !Settings.DISABLE_EFFECTS && owner == AbstractDungeon.player && !owner.isDead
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
        if (mode == BerserkerRules.Mode.ORDINARY) HuaJinBlock.stopDeflecting(owner);
    }

    @Override public void stackPower(int ignored) {}

    /** Called once when the previous enemy turn's actual HP loss is rolled over. */
    public static void afterAttackLoss(AbstractCreature player) {
        AbstractPower mode = player.getPower(POWER_ID);
        if (mode == null || !uncontrolled(player)) return;
        mode.flash();
        AbstractDungeon.actionManager.addToBottom(new ApplyPowerAction(player, player, new StrengthPower(player, 1), 1));
        AbstractDungeon.actionManager.addToBottom(new ApplyPowerAction(player, player, new LoseStrengthPower(player, 1), 1));
    }

    @Override public float atDamageFinalGive(float damage, DamageInfo.DamageType type, AbstractCard card) {
        if (card == null || card.type != AbstractCard.CardType.ATTACK || type != DamageInfo.DamageType.NORMAL)
            return damage;
        return suppressed() ? damage : mode.damageFor(damage, owner.currentHealth, owner.maxHealth);
    }

    @Override public void updateDescription() {
        description = CardCrawlGame.languagePack.getPowerStrings(ID).DESCRIPTIONS[0];
    }
}
