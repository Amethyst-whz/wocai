package wocai.cards;

import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

public class CounterMove extends DeflectionCard {
    public static final String ID = "wocai:CounterMove";

    public CounterMove() {
        super(ID, CardType.ATTACK, CardRarity.UNCOMMON, CardTarget.ENEMY, 1, true);
        baseDamage = damage = 5;
        baseBlock = block = 6;
    }

    @Override public void use(AbstractPlayer player, AbstractMonster target) {
        hit(player, target, damage);
        deflect(player, false);
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeDamage(2);
        upgradeBlock(2);
    }
}
