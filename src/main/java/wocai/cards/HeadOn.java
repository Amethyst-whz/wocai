package wocai.cards;

import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

public class HeadOn extends DuelCard {
    public static final String ID = "wocai:HeadOn";

    public HeadOn() {
        super(ID, CardType.ATTACK, CardRarity.COMMON, CardTarget.ENEMY, 2, false);
        baseDamage = damage = 14;
        baseBlock = block = 5;
    }

    @Override public void use(AbstractPlayer player, AbstractMonster target) {
        boolean attacking = target != null && target.getIntentBaseDmg() >= 0;
        hit(player, target, damage);
        if (attacking) guard(player);
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeDamage(4);
        upgradeBlock(2);
    }
}
