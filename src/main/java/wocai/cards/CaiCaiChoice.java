package wocai.cards;

import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.CardGroup;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;

import java.util.function.Consumer;
import java.util.function.Predicate;

/** Choose a hand card without moving the original out of the hand. */
final class CaiCaiChoice extends AbstractGameAction {
    private final AbstractPlayer player;
    private final String prompt;
    private final Predicate<AbstractCard> eligible;
    private final Consumer<AbstractCard> apply;
    private boolean opened;

    CaiCaiChoice(AbstractPlayer player, String id, Predicate<AbstractCard> eligible, Consumer<AbstractCard> apply) {
        this.player = player;
        this.prompt = CardCrawlGame.languagePack.getCardStrings(id).EXTENDED_DESCRIPTION[0];
        this.eligible = eligible;
        this.apply = apply;
    }

    @Override public void update() {
        if (!opened) {
            CardGroup choices = new CardGroup(CardGroup.CardGroupType.UNSPECIFIED);
            for (AbstractCard card : player.hand.group) if (eligible.test(card)) choices.addToTop(card);
            if (choices.size() <= 1) {
                if (!choices.isEmpty()) apply.accept(choices.getTopCard());
                isDone = true;
                return;
            }
            opened = true;
            AbstractDungeon.gridSelectScreen.open(choices, 1, prompt, false);
            return;
        }

        if (!AbstractDungeon.gridSelectScreen.selectedCards.isEmpty()) {
            AbstractCard selected = AbstractDungeon.gridSelectScreen.selectedCards.get(0);
            AbstractDungeon.gridSelectScreen.selectedCards.clear();
            selected.unhover();
            if (player.hand.contains(selected)) apply.accept(selected);
        }
        player.hand.refreshHandLayout();
        isDone = true;
    }
}
