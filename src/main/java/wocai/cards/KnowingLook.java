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

import java.util.Comparator;

public class KnowingLook extends DuelCard {
    public static final String ID = "wocai:KnowingLook";

    public KnowingLook() {
        super(ID, CardType.SKILL, CardRarity.UNCOMMON, CardTarget.SELF, 1, YeLinEnums.XIONG_YAO_YUE);
        exhaust = true;
    }

    @Override public void use(AbstractPlayer player, AbstractMonster target) {
        addToBot(new FetchCard(player));
    }

    private static class FetchCard extends AbstractGameAction {
        private final AbstractPlayer player;
        private boolean opened;

        FetchCard(AbstractPlayer player) {
            this.player = player;
        }

        @Override public void update() {
            AbstractCard selected = null;
            if (!opened) {
                CardGroup choices = new CardGroup(CardGroup.CardGroupType.UNSPECIFIED);
                for (AbstractCard card : player.drawPile.group) {
                    if (card.type == CardType.SKILL || card.hasTag(YeLinEnums.AMY))
                        choices.addToTop(card);
                }
                if (choices.size() > 1) {
                    // Show a sorted copy, not the draw order.
                    choices.group.sort(Comparator.comparing(c -> c.name));
                    opened = true;
                    String prompt = CardCrawlGame.languagePack.getCardStrings(ID).EXTENDED_DESCRIPTION[0];
                    AbstractDungeon.gridSelectScreen.open(choices, 1, prompt, false);
                    return;
                }
                if (!choices.isEmpty()) selected = choices.getTopCard();
            } else if (!AbstractDungeon.gridSelectScreen.selectedCards.isEmpty()) {
                selected = AbstractDungeon.gridSelectScreen.selectedCards.get(0);
                AbstractDungeon.gridSelectScreen.selectedCards.clear();
            }

            if (selected != null && player.drawPile.contains(selected)) {
                selected.unhover();
                if (player.hand.size() >= BaseMod.MAX_HAND_SIZE) {
                    player.createHandIsFullDialog();
                    player.drawPile.moveToDiscardPile(selected);
                } else {
                    player.drawPile.moveToHand(selected);
                }
            }
            isDone = true;
        }
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeBaseCost(0);
    }
}
