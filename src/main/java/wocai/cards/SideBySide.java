package wocai.cards;

import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import wocai.powers.SideBySidePower;

public class SideBySide extends DuelCard {
    public static final String ID = "wocai:SideBySide";

    public SideBySide() {
        super(ID, CardType.POWER, CardRarity.RARE, CardTarget.SELF, 2, true);
    }

    @Override public void use(AbstractPlayer player, AbstractMonster target) {
        addToBot(new ApplyPowerAction(player, player, new SideBySidePower(player), 1));
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        isInnate = true;
        rawDescription = com.megacrit.cardcrawl.core.CardCrawlGame.languagePack.getCardStrings(ID).UPGRADE_DESCRIPTION;
        initializeDescription();
    }
}
