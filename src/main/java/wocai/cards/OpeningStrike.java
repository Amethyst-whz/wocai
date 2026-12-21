package wocai.cards;

import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import wocai.powers.AttackHistory;

public class OpeningStrike extends ConditionalStrike {
    public static final String ID = "wocai:OpeningStrike";
    private boolean resolving;

    public OpeningStrike() {
        super(ID, CardType.ATTACK, CardRarity.BASIC, CardTarget.ENEMY, 1, false);
        baseDamage = damage = 6;
    }

    @Override protected int extraDamage(AbstractMonster target) {
        return AttackHistory.count() == (resolving ? 1 : 0) ? 3 : 0;
    }

    @Override public void use(AbstractPlayer player, AbstractMonster target) {
        resolving = true;
        try {
            calculateCardDamage(target);
            hit(player, target, damage);
        } finally {
            resolving = false;
        }
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeDamage(3);
    }
}
