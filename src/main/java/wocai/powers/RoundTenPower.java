package wocai.powers;

import com.megacrit.cardcrawl.actions.AbstractGameAction.AttackEffect;
import com.megacrit.cardcrawl.actions.common.DamageRandomEnemyAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

public class RoundTenPower extends DuelPower {
    public static final String POWER_ID = "wocai:RoundTen";
    private final BerserkerRules.Hits hits = new BerserkerRules.Hits();

    public RoundTenPower(AbstractPlayer player, int damage) {
        super(POWER_ID, player, damage, "doubleTap", PowerType.BUFF);
    }

    @Override public void onAttack(DamageInfo info, int damageAmount, AbstractCreature target) {
        // onAttack fires once per struck target, including hits absorbed by Block.
        AbstractCard card = ((AbstractPlayer) owner).cardInUse;
        if (info.owner != owner || info.type != DamageInfo.DamageType.NORMAL
                || !(target instanceof AbstractMonster) || target.isDeadOrEscaped() || target.halfDead
                || card == null || card.type != AbstractCard.CardType.ATTACK) return;
        advance(hits.recordHit());
    }

    public static void afterAttackLoss(AbstractCreature player) {
        RoundTenPower power = (RoundTenPower) player.getPower(POWER_ID);
        if (power != null) power.advance(power.hits.afterAttackLoss());
    }

    private void advance(boolean trigger) {
        if (trigger) {
            flash();
            DamageInfo bonus = new DamageInfo(owner, amount, DamageInfo.DamageType.THORNS);
            addToBot(new DamageRandomEnemyAction(bonus, AttackEffect.BLUNT_HEAVY));
        }
        updateDescription();
    }

    @Override public void updateDescription() {
        String[] t = CardCrawlGame.languagePack.getPowerStrings(ID).DESCRIPTIONS;
        description = t[0] + amount + t[1] + (hits == null ? 0 : hits.progress()) + t[2];
    }
}
