package wocai.cards;

import com.megacrit.cardcrawl.monsters.AbstractMonster;
import wocai.block.DeflectionRules;

public class YieldToForce extends TargetedDeflection {
    public static final String ID = "wocai:YieldToForce";

    public YieldToForce() {
        super(ID, CardType.SKILL, CardRarity.UNCOMMON, 2, 10);
    }

    @Override protected int intentBonus(AbstractMonster target) {
        return DeflectionRules.intentBonus(target.getIntentDmg());
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeBlock(4);
    }
}
