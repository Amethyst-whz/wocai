package wocai.cards;

import com.megacrit.cardcrawl.actions.common.DrawCardAction;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

public class QuickChop extends DuelCard {
    public static final String ID = "wocai:QuickChop";

    public QuickChop() {
        super(ID, CardType.ATTACK, CardRarity.COMMON, CardTarget.ENEMY, 0, true);
        baseDamage = damage = 4;
    }

    @Override public void use(AbstractPlayer player, AbstractMonster target) {
        hit(player, target, damage);
        if (played().size() == 1) addToBot(new DrawCardAction(1));
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeDamage(2);
    }
}
