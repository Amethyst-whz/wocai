package wocai.cards;

import com.megacrit.cardcrawl.actions.common.DrawCardAction;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import wocai.block.HuaJinCounter;

public class FarmersFists extends FaJinCombo {
    public static final String ID = "wocai:FarmersFists";

    public FarmersFists() {
        super(ID, 2, 5, 9, 3);
    }

    @Override protected void afterRelease(AbstractPlayer player, int paid) {
        int draw = HuaJinCounter.punchDraw(paid);
        if (draw > 0) addToBot(new DrawCardAction(player, draw));
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeDamage(1);
        upgradeMagicNumber(3);
    }
}
