package wocai.cards;

import basemod.BaseMod;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.GainBlockAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.CardGroup;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import wocai.enums.YeLinEnums;

public class CatchEveryCup extends DuelCard {
    public static final String ID = "wocai:CatchEveryCup";

    public CatchEveryCup() {
        super(ID, CardType.SKILL, CardRarity.UNCOMMON, CardTarget.SELF, 1, YeLinEnums.SU_QIAO);
        baseMagicNumber = magicNumber = 3;
    }

    @Override public void use(AbstractPlayer player, AbstractMonster target) {
        addToBot(new CupAction(player, magicNumber));
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeMagicNumber(1);
    }

    // Leave the cards in the draw pile until confirmation: an empty selection is valid.
    private static class CupAction extends AbstractGameAction {
        private final AbstractPlayer player;
        private final int blockPerCard;
        private CardGroup options;

        CupAction(AbstractPlayer player, int blockPerCard) {
            this.player = player;
            this.blockPerCard = blockPerCard;
        }

        @Override public void update() {
            if (options == null) {
                options = new CardGroup(CardGroup.CardGroupType.UNSPECIFIED);
                int size = player.drawPile.size();
                for (int i = 0; i < Math.min(3, size); i++)
                    options.addToTop(player.drawPile.group.get(size - 1 - i));
                int limit = Math.min(options.size(), BaseMod.MAX_HAND_SIZE - player.hand.size());
                if (limit > 0) {
                    String prompt = CardCrawlGame.languagePack.getCardStrings(ID).EXTENDED_DESCRIPTION[0];
                    AbstractDungeon.gridSelectScreen.open(options, limit, true, String.format(prompt, limit, blockPerCard));
                    return;
                }
            } else {
                for (AbstractCard card : AbstractDungeon.gridSelectScreen.selectedCards) {
                    if (options.contains(card) && player.drawPile.contains(card)
                            && player.hand.size() < BaseMod.MAX_HAND_SIZE)
                        player.drawPile.moveToHand(card);
                }
                AbstractDungeon.gridSelectScreen.selectedCards.clear();
            }
            int returned = 0;
            for (AbstractCard card : options.group) {
                card.unhover();
                if (player.drawPile.contains(card)) returned++;
            }
            if (returned > 0)
                addToTop(new GainBlockAction(player, player, returned * blockPerCard));
            isDone = true;
        }
    }
}
