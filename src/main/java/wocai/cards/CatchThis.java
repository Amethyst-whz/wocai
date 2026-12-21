package wocai.cards;

import basemod.BaseMod;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.CardGroup;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import wocai.enums.YeLinEnums;

public class CatchThis extends DuelCard {
    public static final String ID = "wocai:CatchThis";

    public CatchThis() {
        super(ID, CardType.SKILL, CardRarity.UNCOMMON, CardTarget.SELF, 0, YeLinEnums.SHU_SHA);
        selfRetain = true;
        exhaust = true;
    }

    @Override public void use(AbstractPlayer player, AbstractMonster target) {
        boolean attacked = played().stream().anyMatch(c -> c.type == CardType.ATTACK);
        addToBot(new Retrieve(player, attacked ? CardType.SKILL : CardType.ATTACK, upgraded));
    }

    private static class Retrieve extends AbstractGameAction {
        private final AbstractPlayer player;
        private final CardType wanted;
        private final boolean discount;
        private boolean opened;

        Retrieve(AbstractPlayer player, CardType wanted, boolean discount) {
            this.player = player;
            this.wanted = wanted;
            this.discount = discount;
        }

        @Override public void update() {
            AbstractCard card = null;
            CardGroup discard = player.discardPile;
            if (!opened) {
                if (player.hand.size() >= BaseMod.MAX_HAND_SIZE || AbstractDungeon.getMonsters().areMonstersBasicallyDead()) {
                    isDone = true;
                    return;
                }
                CardGroup choices = new CardGroup(CardGroup.CardGroupType.UNSPECIFIED);
                for (AbstractCard option : discard.group)
                    if (option.type == wanted) choices.addToTop(option);
                if (choices.size() > 1) {
                    opened = true;
                    String[] prompts = CardCrawlGame.languagePack.getCardStrings(ID).EXTENDED_DESCRIPTION;
                    AbstractDungeon.gridSelectScreen.open(choices, 1, prompts[wanted == CardType.ATTACK ? 0 : 1], false);
                    return;
                }
                if (!choices.isEmpty()) card = choices.getTopCard();
            } else if (!AbstractDungeon.gridSelectScreen.selectedCards.isEmpty()) {
                card = AbstractDungeon.gridSelectScreen.selectedCards.get(0);
                AbstractDungeon.gridSelectScreen.selectedCards.clear();
            }
            if (card != null && discard.contains(card) && player.hand.size() < BaseMod.MAX_HAND_SIZE) {
                card.unhover();
                discard.moveToHand(card);
                if (discount && card.costForTurn > 0) card.setCostForTurn(card.costForTurn - 1);
            }
            isDone = true;
        }
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        rawDescription = CardCrawlGame.languagePack.getCardStrings(ID).UPGRADE_DESCRIPTION;
        initializeDescription();
    }
}
