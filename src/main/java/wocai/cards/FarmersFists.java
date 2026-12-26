package wocai.cards;

import com.megacrit.cardcrawl.monsters.AbstractMonster;
import wocai.block.HuaJinCounter;

public class FarmersFists extends FaJinCombo {
    public static final String ID = "wocai:FarmersFists";

    public FarmersFists() {
        super(ID, 2, 5, 9, 3);
    }

    @Override protected int comboBonus(AbstractMonster target) {
        return HuaJinCounter.farmersBonus(super.comboBonus(target));
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeDamage(1);
        upgradeMagicNumber(3);
    }
}
