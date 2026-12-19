package wocai.cards;

import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

public class Uppercut extends DuelCard {
    public static final String ID = "wocai:Uppercut";

    public Uppercut() {
        super(ID, CardType.ATTACK, CardRarity.COMMON, CardTarget.ENEMY, 1, false);
        baseDamage = damage = 9;
    }

    @Override public void use(AbstractPlayer player, AbstractMonster target) {
        hit(player, target, damage);
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeDamage(3);
    }
}
