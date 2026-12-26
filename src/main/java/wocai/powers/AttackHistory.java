package wocai.powers;

import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;

/** The game records each card after onPlayCard and before use. */
public final class AttackHistory {
    private AttackHistory() {}

    static boolean openingPair() {
        java.util.List<AbstractCard> history = AbstractDungeon.actionManager.cardsPlayedThisTurn;
        return openingPair(count(), !history.isEmpty()
                && history.get(history.size() - 1).type == AbstractCard.CardType.ATTACK);
    }

    static boolean openingPair(int previousAttacks, boolean previousIsAttack) {
        return previousAttacks == 1 && previousIsAttack;
    }

    public static int count() {
        if (AbstractDungeon.actionManager == null) return 0;
        int result = 0;
        for (AbstractCard card : AbstractDungeon.actionManager.cardsPlayedThisTurn)
            if (card.type == AbstractCard.CardType.ATTACK) result++;
        return result;
    }
}
