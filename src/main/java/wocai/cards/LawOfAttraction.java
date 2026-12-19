package wocai.cards;

import com.megacrit.cardcrawl.actions.common.DrawCardAction;
import com.megacrit.cardcrawl.actions.common.MakeTempCardInDrawPileAction;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import wocai.enums.YeLinEnums;

public class LawOfAttraction extends DuelCard {
    public static final String ID = "wocai:LawOfAttraction";

    public LawOfAttraction() {
        super(ID, CardType.SKILL, CardRarity.SPECIAL, CardTarget.SELF, 1, YeLinEnums.GONG_CAI_CAI);
        exhaust = true;
        tags.add(CardTags.HEALING);
        cardsToPreview = new WishGranted();
    }

    @Override public void use(AbstractPlayer player, AbstractMonster target) {
        WishGranted next = new WishGranted();
        if (upgraded) next.upgrade();
        addToBot(new MakeTempCardInDrawPileAction(next, 1, true, true));
        addToBot(new DrawCardAction(2));
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        cardsToPreview.upgrade();
        rawDescription = com.megacrit.cardcrawl.core.CardCrawlGame.languagePack.getCardStrings(ID).UPGRADE_DESCRIPTION;
        initializeDescription();
    }
}
