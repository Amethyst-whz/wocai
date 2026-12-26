package wocai.cards;

import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import wocai.enums.YeLinEnums;
import wocai.powers.EagleEyePower;

public class EagleEye extends DuelCard implements AimCard {
    public EagleEye() {
        super("wocai:EagleEye", CardType.POWER, CardRarity.RARE, CardTarget.SELF, 2, YeLinEnums.SHU_SHA);
        baseMagicNumber = magicNumber = 8;
    }

    @Override public void use(AbstractPlayer player, AbstractMonster target) {
        addToBot(new ApplyPowerAction(player, player, new EagleEyePower(player, magicNumber), magicNumber));
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeMagicNumber(4);
    }
}
