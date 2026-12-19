package wocai.cards;

import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import wocai.powers.BorrowMomentumPower;

public class BorrowMomentum extends DuelCard {
    public static final String ID = "wocai:BorrowMomentum";

    public BorrowMomentum() {
        super(ID, CardType.POWER, CardRarity.UNCOMMON, CardTarget.SELF, 1, false);
        baseMagicNumber = magicNumber = 2;
    }

    @Override public void use(AbstractPlayer player, AbstractMonster target) {
        addToBot(new ApplyPowerAction(player, player, new BorrowMomentumPower(player, magicNumber), magicNumber));
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeMagicNumber(1);
    }
}
