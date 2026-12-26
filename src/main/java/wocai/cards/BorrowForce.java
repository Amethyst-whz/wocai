package wocai.cards;

import com.megacrit.cardcrawl.characters.AbstractPlayer;
import wocai.block.HuaJinBlock;
import wocai.block.HuaJinCounter;

public class BorrowForce extends FaJinAttack {
    public BorrowForce() {
        super("wocai:BorrowForce", CardRarity.COMMON, false, 1, 7, ALL);
    }

    @Override protected void afterRelease(AbstractPlayer player, int paid) {
        int guard = HuaJinCounter.borrowedGuard(paid, upgraded);
        if (guard > 0) addToBot(new HuaJinBlock(player, guard, false));
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeDamage(3);
        rawDescription = com.megacrit.cardcrawl.core.CardCrawlGame.languagePack.getCardStrings(cardID).UPGRADE_DESCRIPTION;
        initializeDescription();
    }
}
