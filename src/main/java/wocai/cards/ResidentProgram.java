package wocai.cards;

import basemod.BaseMod;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.CardGroup;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import wocai.enums.YeLinEnums;

public class ResidentProgram extends CharacterCard {
    public static final String ID = "wocai:ResidentProgram";
    private static final CardStrings TEXT = CardCrawlGame.languagePack.getCardStrings(ID);

    public ResidentProgram() {
        super(ID, TEXT.NAME, "wocai/images/cards/skill/default.png", 0, TEXT.DESCRIPTION,
                CardType.SKILL, CardColor.COLORLESS, CardRarity.SPECIAL, CardTarget.SELF, YeLinEnums.XIAO_YIN);
        baseMagicNumber = magicNumber = 3;
        exhaust = true;
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeMagicNumber(2);
    }

    @Override public void use(AbstractPlayer player, AbstractMonster monster) {
        addToBot(new SelectTop(player, magicNumber));
    }

    private static class SelectTop extends AbstractGameAction {
        private final AbstractPlayer player;
        private final int limit;
        private boolean opened;

        SelectTop(AbstractPlayer player, int limit) {
            this.player = player;
            this.limit = limit;
        }

        @Override public void update() {
            CardGroup pile = player.drawPile;
            AbstractCard selected;
            if (!opened) {
                if (pile.isEmpty() || player.hand.size() >= BaseMod.MAX_HAND_SIZE
                        || AbstractDungeon.getMonsters().areMonstersBasicallyDead()) {
                    isDone = true;
                    return;
                }
                if (pile.size() > 1) {
                    // The top is the last element. The grid gets references, never a shuffled copy.
                    CardGroup view = new CardGroup(CardGroup.CardGroupType.UNSPECIFIED);
                    for (int i = 1; i <= Math.min(limit, pile.size()); i++)
                        view.addToTop(pile.group.get(pile.size() - i));
                    opened = true;
                    AbstractDungeon.gridSelectScreen.open(view, 1, TEXT.EXTENDED_DESCRIPTION[0], false);
                    return;
                }
                selected = pile.getTopCard();
            } else {
                if (AbstractDungeon.gridSelectScreen.selectedCards.isEmpty()) return;
                selected = AbstractDungeon.gridSelectScreen.selectedCards.get(0);
                AbstractDungeon.gridSelectScreen.selectedCards.clear();
            }
            if (pile.contains(selected) && player.hand.size() < BaseMod.MAX_HAND_SIZE) {
                selected.unhover();
                pile.moveToHand(selected);
            }
            isDone = true;
        }
    }
}
