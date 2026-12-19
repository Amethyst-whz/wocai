package wocai.cards;

import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import wocai.block.HuaJinCounter;

public class CollateralDamage extends FaJinAttack {
    public CollateralDamage() {
        super("wocai:CollateralDamage", CardRarity.UNCOMMON, true, 0, 3, 10);
    }

    @Override protected int extraDamage(AbstractMonster target) {
        return HuaJinCounter.areaBonus(super.extraDamage(target));
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeDamage(2);
        upgradeMagicNumber(5);
        rawDescription = CardCrawlGame.languagePack.getCardStrings(cardID).UPGRADE_DESCRIPTION;
        initializeDescription();
    }
}
