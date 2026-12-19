package wocai.cards;

import com.megacrit.cardcrawl.characters.AbstractPlayer;
import wocai.block.HuaJinBlock;
import wocai.block.HuaJinCounter;

public class BorrowForce extends FaJinAttack {
    public BorrowForce() {
        super("wocai:BorrowForce", CardRarity.COMMON, false, 1, 8, 6);
    }

    @Override protected void afterRelease(AbstractPlayer player, int paid) {
        int guard = HuaJinCounter.borrowedGuard(paid);
        if (guard > 0) addToBot(new HuaJinBlock(player, guard, false));
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeDamage(3);
        upgradeMagicNumber(2);
    }
}
