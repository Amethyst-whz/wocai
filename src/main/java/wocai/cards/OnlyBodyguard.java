package wocai.cards;

import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import wocai.enums.YeLinEnums;
import wocai.powers.OnlyBodyguardPower;

public class OnlyBodyguard extends DuelCard {
    public static final String ID = "wocai:OnlyBodyguard";

    public OnlyBodyguard() {
        super(ID, CardType.POWER, CardRarity.UNCOMMON, CardTarget.SELF, 1, YeLinEnums.AMY);
        baseBlock = block = 6;
        baseMagicNumber = magicNumber = 4;
    }

    @Override public void use(AbstractPlayer player, AbstractMonster target) {
        guard(player);
        addToBot(new ApplyPowerAction(player, player, new OnlyBodyguardPower(player, magicNumber), magicNumber));
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeBlock(3);
        upgradeMagicNumber(2);
    }
}
