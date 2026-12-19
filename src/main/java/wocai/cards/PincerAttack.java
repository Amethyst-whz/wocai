package wocai.cards;

import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

public class PincerAttack extends DuelCard {
    public static final String ID = "wocai:PincerAttack";

    public PincerAttack() {
        super(ID, CardType.ATTACK, CardRarity.COMMON, CardTarget.ENEMY, 1, true);
        baseDamage = damage = 8;
    }

    @Override public void use(AbstractPlayer player, AbstractMonster target) {
        hit(player, target, damage);
        int before = played().size() - 2;
        if (before >= 0 && isYeLin(played().get(before))) hit(player, target, secondaryDamage(target, 5));
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeDamage(3);
    }
}
