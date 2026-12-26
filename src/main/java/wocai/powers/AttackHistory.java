package wocai.powers;

import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;

/** The game records each card after onPlayCard and before use. */
public final class AttackHistory {
    private AttackHistory() {}

    static boolean inOpeningChain() {
        return inOpeningChain(AbstractDungeon.actionManager.cardsPlayedThisTurn.size(), count());
    }

    static boolean inOpeningChain(int played, int attacks) {
        return played > 0 && played == attacks;
    }

    public static int count() {
        if (AbstractDungeon.actionManager == null) return 0;
        int result = 0;
        for (AbstractCard card : AbstractDungeon.actionManager.cardsPlayedThisTurn)
            if (card.type == AbstractCard.CardType.ATTACK) result++;
        return result;
    }
}
