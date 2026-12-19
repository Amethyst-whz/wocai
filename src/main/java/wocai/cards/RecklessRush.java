package wocai.cards;

import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.GameActionManager;
import com.megacrit.cardcrawl.actions.common.DrawCardAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.screens.select.HandCardSelectScreen;
import wocai.powers.BerserkerModePower;

public class RecklessRush extends DuelCard {
    public static final String ID = "wocai:RecklessRush";

    public RecklessRush() {
        super(ID, CardType.ATTACK, CardRarity.COMMON, CardTarget.ENEMY, 1, false);
        baseDamage = damage = 8;
    }

    @Override public void use(AbstractPlayer player, AbstractMonster target) {
        hit(player, target, damage);
        if (BerserkerModePower.level(player) >= 2) addToBot(new OptionalDiscard(player));
    }

    // DiscardAction automatically discards a lone card. This choice must always be optional.
    private static class OptionalDiscard extends AbstractGameAction {
        private final AbstractPlayer player;
        private boolean opened;

        OptionalDiscard(AbstractPlayer player) {
            this.player = player;
        }

        @Override public void update() {
            HandCardSelectScreen screen = AbstractDungeon.handCardSelectScreen;
            if (!opened) {
                if (player.hand.isEmpty() || AbstractDungeon.getMonsters().areMonstersBasicallyDead()) {
                    isDone = true;
                    return;
                }
                opened = true;
                screen.open(CardCrawlGame.languagePack.getCardStrings(ID).EXTENDED_DESCRIPTION[0], 1, false, true);
                return;
            }
            if (!screen.wereCardsRetrieved) {
                if (!screen.selectedCards.isEmpty()) {
                    AbstractCard chosen = screen.selectedCards.getTopCard();
                    player.hand.moveToDiscardPile(chosen);
                    chosen.triggerOnManualDiscard();
                    GameActionManager.incrementDiscard(false);
                    addToTop(new DrawCardAction(1));
                }
                screen.wereCardsRetrieved = true;
                player.hand.refreshHandLayout();
            }
            isDone = true;
        }
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeDamage(3);
    }
}
