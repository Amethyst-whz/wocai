package wocai.powers;

import com.megacrit.cardcrawl.actions.common.RemoveSpecificPowerAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.localization.PowerStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.AbstractPower;

public class CalmAmyPower extends AbstractPower {
    public static final String POWER_ID = "wocai:CalmAmy";
    public static final int SKILLS = 2;
    private static final PowerStrings TEXT = CardCrawlGame.languagePack.getPowerStrings(POWER_ID);
    private boolean lastTurn;

    public CalmAmyPower(AbstractPlayer player) {
        owner = player;
        ID = POWER_ID;
        name = TEXT.NAME;
        // An intrinsic cost, so Artifact and debuff removal cannot waive it.
        type = PowerType.BUFF;
        loadRegion("entangle");
        amount = SKILLS;
        updateDescription();
    }

    @Override public void stackPower(int ignored) {
        // Replayed attacks impose the same next two skills, not four.
        amount = SKILLS;
        lastTurn = false;
        updateDescription();
    }

    @Override public boolean canPlayCard(AbstractCard card) {
        return amount == 0 || card.isInAutoplay || card.type == AbstractCard.CardType.SKILL;
    }

    @Override public void onPlayCard(AbstractCard card, AbstractMonster target) {
        if (amount == 0 || card.isInAutoplay || card.type != AbstractCard.CardType.SKILL) return;
        flash();
        if (--amount == 0) removeRestriction();
        else updateDescription();
    }

    @Override public void atEndOfTurn(boolean isPlayer) {
        if (!isPlayer || amount == 0) return;
        if (lastTurn) {
            removeRestriction();
        } else {
            lastTurn = true;
            updateDescription();
        }
    }

    private void removeRestriction() {
        amount = 0;
        addToTop(new RemoveSpecificPowerAction(owner, owner, this));
    }

    @Override public void updateDescription() {
        description = TEXT.DESCRIPTIONS[0] + amount + TEXT.DESCRIPTIONS[lastTurn ? 2 : 1];
    }
}
