package wocai.cards;

import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import wocai.enums.YeLinEnums;
import wocai.powers.AimPower;

public class PoliceRevolver extends CharacterCard implements AimCard {
    public static final String ID = "wocai:PoliceRevolver";
    private static final CardStrings TEXT = CardCrawlGame.languagePack.getCardStrings(ID);

    public PoliceRevolver() {
        super(ID, TEXT.NAME, "wocai/images/cards/skill/default.png", 1, TEXT.DESCRIPTION,
                CardType.SKILL, CardColor.COLORLESS, CardRarity.SPECIAL, CardTarget.ENEMY, YeLinEnums.SHU_SHA);
        baseMagicNumber = magicNumber = 6;
        exhaust = true;
    }

    @Override public void use(AbstractPlayer player, AbstractMonster enemy) {
        for (int i = 0; i < 6; i++) AimPower.mark(player, enemy, magicNumber);
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeMagicNumber(2);
    }
}
