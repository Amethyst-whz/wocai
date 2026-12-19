package wocai.cards;

import com.megacrit.cardcrawl.actions.common.RemoveAllBlockAction;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

public class IronShoulder extends DuelCard {
    public static final String ID = "wocai:IronShoulder";

    public IronShoulder() {
        super(ID, CardType.ATTACK, CardRarity.UNCOMMON, CardTarget.ENEMY, 2, false);
        baseDamage = damage = 5;
    }

    @Override public void use(AbstractPlayer player, AbstractMonster target) {
        addToBot(new RemoveAllBlockAction(target, player));
        for (int i = 0; i < 3; i++) hit(player, target, damage);
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeDamage(2);
    }
}
