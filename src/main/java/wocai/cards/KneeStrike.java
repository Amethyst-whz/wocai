package wocai.cards;

import com.megacrit.cardcrawl.actions.GameActionManager;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

public class KneeStrike extends ConditionalStrike {
    public static final String ID = "wocai:KneeStrike";

    public KneeStrike() {
        super(ID, CardType.ATTACK, CardRarity.COMMON, CardTarget.ENEMY, 1, false);
        baseDamage = damage = 8;
    }

    @Override protected int extraDamage(AbstractMonster target) {
        return GameActionManager.damageReceivedThisTurn > 0 ? 6 : 0;
    }

    @Override public void use(AbstractPlayer player, AbstractMonster target) {
        calculateCardDamage(target);
        hit(player, target, damage);
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeDamage(3);
    }
}
