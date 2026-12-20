package wocai.cards;

import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.CardGroup;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import wocai.enums.YeLinEnums;

public class IronBridge extends DeflectionCard {
    public static final String ID = "wocai:IronBridge";

    public IronBridge() {
        super(ID, CardType.ATTACK, CardRarity.COMMON, CardTarget.ENEMY, 1, true);
        baseDamage = damage = 4;
        baseBlock = block = 4;
    }

    @Override public void use(AbstractPlayer player, AbstractMonster target) {
        hit(player, target, damage);
        deflect(player, false);
        addToBot(new PrepareCounter(player.discardPile));
    }

    private static class PrepareCounter extends AbstractGameAction {
        private final CardGroup discard;
        private boolean opened;

        PrepareCounter(CardGroup discard) {
            this.discard = discard;
        }

        @Override public void update() {
            if (!opened) {
                CardGroup choices = new CardGroup(CardGroup.CardGroupType.UNSPECIFIED);
                for (AbstractCard card : discard.group)
                    if (card.hasTag(YeLinEnums.FA_JIN)) choices.addToTop(card);
                if (choices.isEmpty() || AbstractDungeon.getMonsters().areMonstersBasicallyDead()) {
                    isDone = true;
                    return;
                }
                opened = true;
                String prompt = CardCrawlGame.languagePack.getCardStrings(ID).EXTENDED_DESCRIPTION[0];
                // A single eligible card is optional too.
                AbstractDungeon.gridSelectScreen.open(choices, 1, prompt, false, false, true, false);
                return;
            }
            if (!AbstractDungeon.gridSelectScreen.selectedCards.isEmpty()) {
                AbstractCard selected = AbstractDungeon.gridSelectScreen.selectedCards.get(0);
                AbstractDungeon.gridSelectScreen.selectedCards.clear();
                selected.unhover();
                if (discard.contains(selected)) discard.moveToDeck(selected, false);
            }
            isDone = true;
        }
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeDamage(2);
        upgradeBlock(1);
    }
}
