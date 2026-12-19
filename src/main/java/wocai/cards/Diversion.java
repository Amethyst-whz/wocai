package wocai.cards;

import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

public class Diversion extends DuelCard {
    public static final String ID = "wocai:Diversion";

    public Diversion() {
        super(ID, CardType.SKILL, CardRarity.UNCOMMON, CardTarget.ENEMY, 1, true);
        baseBlock = block = 7;
        baseDamage = damage = 10;
    }

    @Override public void use(AbstractPlayer player, AbstractMonster target) {
        guard(player);
        if (AbstractDungeon.getMonsters().monsters.stream().filter(m -> !m.isDeadOrEscaped() && !m.halfDead).count() >= 2)
            hit(player, target, damage);
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeBlock(3);
        upgradeDamage(4);
    }
}
