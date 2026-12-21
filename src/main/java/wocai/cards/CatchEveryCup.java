package wocai.cards;

import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.CardGroup;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import wocai.enums.YeLinEnums;

import java.util.ArrayList;
import java.util.List;

public class CatchEveryCup extends DuelCard {
    public static final String ID = "wocai:CatchEveryCup";

    public CatchEveryCup() {
        super(ID, CardType.SKILL, CardRarity.UNCOMMON, CardTarget.SELF, 1, YeLinEnums.SU_QIAO);
        exhaust = true;
    }

    @Override public void use(AbstractPlayer player, AbstractMonster target) {
        final boolean choose = upgraded;
        addToBot(new AbstractGameAction() {
            private boolean selecting;

            @Override public void update() {
                if (selecting) {
                    if (AbstractDungeon.isScreenUp) return;
                    for (AbstractCard card : AbstractDungeon.gridSelectScreen.selectedCards) {
                        card.unhover();
                        if (player.hand.contains(card)) card.retain = true;
                    }
                    AbstractDungeon.gridSelectScreen.selectedCards.clear();
                    player.hand.refreshHandLayout();
                } else {
                    List<AbstractCard> options = new ArrayList<>(player.hand.group);
                    if (options.size() <= 3) {
                        for (AbstractCard card : options) card.retain = true;
                    } else if (choose) {
                        CardGroup choices = new CardGroup(CardGroup.CardGroupType.UNSPECIFIED);
                        choices.group.addAll(options);
                        selecting = true;
                        String prompt = CardCrawlGame.languagePack.getCardStrings(ID).EXTENDED_DESCRIPTION[0];
                        AbstractDungeon.gridSelectScreen.open(choices, 3, prompt, false);
                        return;
                    } else {
                        for (int i = 0; i < 3; i++)
                            options.remove(AbstractDungeon.cardRandomRng.random(options.size() - 1)).retain = true;
                    }
                }
                isDone = true;
            }
        });
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        rawDescription = CardCrawlGame.languagePack.getCardStrings(ID).UPGRADE_DESCRIPTION;
        initializeDescription();
    }
}
