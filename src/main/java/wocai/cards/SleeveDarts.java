package wocai.cards;

import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import wocai.enums.YeLinEnums;
import wocai.powers.AimPower;

public class SleeveDarts extends DuelCard implements AimCard {
    public static final String ID = "wocai:SleeveDarts";

    public SleeveDarts() {
        super(ID, CardType.SKILL, CardRarity.COMMON, CardTarget.ALL_ENEMY, 1, YeLinEnums.SHU_SHA);
        baseMagicNumber = magicNumber = 10;
    }

    @Override public void use(AbstractPlayer player, AbstractMonster target) {
        AimPower.markAll(player, magicNumber);
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeMagicNumber(4);
    }
}
