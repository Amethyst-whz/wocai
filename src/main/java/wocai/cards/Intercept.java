package wocai.cards;

import com.megacrit.cardcrawl.monsters.AbstractMonster;
import wocai.block.DeflectionRules;

public class Intercept extends TargetedDeflection {
    public static final String ID = "wocai:Intercept";

    public Intercept() {
        super(ID, CardType.ATTACK, CardRarity.COMMON, 1, 4);
        baseDamage = damage = 4;
    }

    @Override protected int intentBonus(AbstractMonster target) {
        return DeflectionRules.interceptBonus(target.getIntentBaseDmg() >= 0);
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeDamage(2);
    }
}
