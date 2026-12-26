package wocai.powers;

import com.megacrit.cardcrawl.actions.common.GainBlockAction;
import com.megacrit.cardcrawl.actions.common.HealAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

public class UnstoppablePower extends DuelPower {
    public static final String POWER_ID = "wocai:Unstoppable";

    private boolean recovered;

    public UnstoppablePower(AbstractCreature player, int amount) {
        super(POWER_ID, player, amount, "armor", PowerType.BUFF);
    }

    @Override public void updateDescription() {
        String[] parts = com.megacrit.cardcrawl.core.CardCrawlGame.languagePack.getPowerStrings(ID).DESCRIPTIONS;
        description = parts[0] + amount + parts[1] + (recovered ? parts[3] : parts[2]);
    }

    @Override public void onPlayCard(AbstractCard card, AbstractMonster target) {
        if (card.type != AbstractCard.CardType.ATTACK) return;
        if (AttackHistory.count() >= 2) return;
        flash();
        addToBot(new GainBlockAction(owner, owner, amount));
        if (!recovered && owner.currentHealth < owner.maxHealth && BerserkerModePower.active(owner)) {
            recovered = true;
            addToBot(new HealAction(owner, owner, 5));
            updateDescription();
        }
    }
}
