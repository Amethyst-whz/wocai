package wocai.cards;

import basemod.abstracts.CustomCard;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import wocai.powers.NamelessBulletPower;

public class NamelessBullet extends CustomCard {
    public static final String ID = "wocai:NamelessBullet";
    private static final CardStrings TEXT = CardCrawlGame.languagePack.getCardStrings(ID);

    public NamelessBullet() {
        super(ID, TEXT.NAME, "wocai/images/cards/power/default.png", 1, TEXT.DESCRIPTION,
                CardType.POWER, CardColor.RED, CardRarity.RARE, CardTarget.SELF);
        tags.add(wocai.enums.YeLinEnums.SHU_SHA);
        baseMagicNumber = magicNumber = 40;
    }

    @Override public void use(AbstractPlayer player, AbstractMonster target) {
        addToBot(new ApplyPowerAction(player, player, new NamelessBulletPower(player, magicNumber), magicNumber));
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeBaseCost(0);
        upgradeMagicNumber(10);
        initializeDescription();
    }
}
