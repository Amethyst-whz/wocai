package wocai.cards;

import basemod.BaseMod;
import com.megacrit.cardcrawl.actions.utility.ScryAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.CardGroup;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import wocai.enums.YeLinEnums;

public class TwoAlbums extends DuelCard {
    public static final String ID = "wocai:TwoAlbums";

    public TwoAlbums() {
        super(ID, CardType.SKILL, CardRarity.UNCOMMON, CardTarget.SELF, 1, YeLinEnums.SHU_SHA);
        baseMagicNumber = magicNumber = 4;
    }

    @Override public void use(AbstractPlayer player, AbstractMonster target) {
        addToBot(new AlbumScry(magicNumber));
    }

    private static class AlbumScry extends ScryAction {
        private boolean selecting, picked;

        AlbumScry(int count) { super(count); }

        @Override public void update() {
            AbstractPlayer p = AbstractDungeon.player;
            if (!picked) {
                if (!selecting && !p.drawPile.isEmpty() && p.hand.size() < BaseMod.MAX_HAND_SIZE
                        && !AbstractDungeon.getMonsters().areMonstersBasicallyDead()) {
                    // The original ScryAction constructor has already applied Golden Eye.
                    CardGroup options = new CardGroup(CardGroup.CardGroupType.UNSPECIFIED);
                    for (int i = 0; i < Math.min(p.drawPile.size(), amount); i++)
                        options.addToTop(p.drawPile.group.get(p.drawPile.size() - i - 1));
                    selecting = true;
                    String prompt = CardCrawlGame.languagePack.getCardStrings(ID).EXTENDED_DESCRIPTION[0];
                    AbstractDungeon.gridSelectScreen.open(options, 1, prompt, false, false, true, false);
                    return;
                }
                if (selecting && !AbstractDungeon.gridSelectScreen.selectedCards.isEmpty()) {
                    AbstractCard card = AbstractDungeon.gridSelectScreen.selectedCards.get(0);
                    AbstractDungeon.gridSelectScreen.selectedCards.clear();
                    card.unhover();
                    if (p.drawPile.contains(card) && p.hand.size() < BaseMod.MAX_HAND_SIZE) {
                        p.drawPile.moveToHand(card);
                        amount--; // Do not reveal an additional card.
                    }
                }
                picked = true;
            }
            // Vanilla scry handles discard selection and all onScry / triggerOnScry hooks once.
            super.update();
        }
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeBaseCost(0);
    }
}
