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
import wocai.powers.AimPower;

public class CatchThis extends DuelCard implements AimCard {
    public static final String ID = "wocai:CatchThis";

    public CatchThis() {
        super(ID, CardType.SKILL, CardRarity.UNCOMMON, CardTarget.SELF, 0, YeLinEnums.SHU_SHA);
        baseMagicNumber = magicNumber = 6;
        selfRetain = true;
        exhaust = true;
    }

    @Override public void use(AbstractPlayer player, AbstractMonster target) {
        addToBot(new Retrieve(player, magicNumber));
    }

    private static class Retrieve extends AbstractGameAction {
        private final AbstractPlayer player;
        private final int aim;
        private boolean opened;

        Retrieve(AbstractPlayer player, int aim) {
            this.player = player;
            this.aim = aim;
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
                for (AbstractCard option : discard.group) choices.addToTop(option);
                if (choices.size() > 1) {
                    opened = true;
                    String[] prompts = CardCrawlGame.languagePack.getCardStrings(ID).EXTENDED_DESCRIPTION;
                    AbstractDungeon.gridSelectScreen.open(choices, 1, prompts[0], false);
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
                if (card instanceof AimCard && card.costForTurn > 0) card.setCostForTurn(card.costForTurn - 1);
                AimPower.History.retrieved.get(player).merge(card, aim, Integer::sum);
            }
            isDone = true;
        }
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeMagicNumber(3);
    }
}
