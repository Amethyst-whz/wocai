package wocai.cards;

import com.megacrit.cardcrawl.actions.common.MakeTempCardInDrawPileAction;
import com.megacrit.cardcrawl.actions.utility.ScryAction;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import wocai.enums.YeLinEnums;

public class QuietPrayer extends DuelCard {
    public static final String ID = "wocai:QuietPrayer";

    public QuietPrayer() {
        super(ID, CardType.SKILL, CardRarity.RARE, CardTarget.SELF, 0, YeLinEnums.GONG_CAI_CAI);
        exhaust = true;
        tags.add(CardTags.HEALING);
        cardsToPreview = new LawOfAttraction();
    }

    @Override public void use(AbstractPlayer player, AbstractMonster target) {
        addToBot(new ScryAction(2));
        LawOfAttraction next = new LawOfAttraction();
        if (upgraded) next.upgrade();
        addToBot(new MakeTempCardInDrawPileAction(next, 1, true, true));
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        cardsToPreview.upgrade();
        rawDescription = com.megacrit.cardcrawl.core.CardCrawlGame.languagePack.getCardStrings(ID).UPGRADE_DESCRIPTION;
        initializeDescription();
    }
}
