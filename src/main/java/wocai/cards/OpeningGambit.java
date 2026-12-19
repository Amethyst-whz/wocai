package wocai.cards;

import com.megacrit.cardcrawl.actions.common.LoseHPAction;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

public class OpeningGambit extends DuelCard {
    public static final String ID = "wocai:OpeningGambit";

    public OpeningGambit() {
        super(ID, CardType.ATTACK, CardRarity.COMMON, CardTarget.ENEMY, 0, false);
        baseDamage = damage = 9;
    }

    @Override public void use(AbstractPlayer player, AbstractMonster target) {
        addToBot(new LoseHPAction(player, player, 2));
        hit(player, target, damage);
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeDamage(3);
    }
}
