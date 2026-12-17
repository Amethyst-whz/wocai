package wocai.cards;

import basemod.abstracts.CustomCard;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import wocai.powers.BerserkerModePower;

public class BerserkerMode extends CustomCard {
    public static final String ID = "wocai:BerserkerMode";
    private static final CardStrings TEXT = CardCrawlGame.languagePack.getCardStrings(ID);

    public BerserkerMode() {
        super(ID, TEXT.NAME, "wocai/images/cards/power/default.png", 2, TEXT.DESCRIPTION,
                CardType.POWER, CardColor.RED, CardRarity.BASIC, CardTarget.SELF);
        baseMagicNumber = magicNumber = 3;
    }

    @Override
    public void use(AbstractPlayer player, AbstractMonster target) {
        addToBot(new ApplyPowerAction(player, player, new BerserkerModePower(player, magicNumber), 1));
    }

    @Override
    public void upgrade() {
        if (!upgraded) {
            upgradeName();
            upgradeBaseCost(1);
            upgradeMagicNumber(-1);
            initializeDescription();
        }
    }
}
