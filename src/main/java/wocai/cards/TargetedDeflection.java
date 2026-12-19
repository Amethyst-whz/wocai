package wocai.cards;

import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

abstract class TargetedDeflection extends DeflectionCard {
    TargetedDeflection(String id, CardType type, CardRarity rarity, int cost, int guard) {
        super(id, type, rarity, CardTarget.ENEMY, cost, false);
        baseBlock = block = guard;
    }

    protected abstract int intentBonus(AbstractMonster target);

    @Override public void calculateCardDamage(AbstractMonster target) {
        int normal = baseBlock;
        if (target != null) baseBlock += intentBonus(target);
        try {
            // Apply Dexterity and Frail once to the combined block.
            super.calculateCardDamage(target);
        } finally {
            baseBlock = normal;
        }
        isBlockModified = block != normal;
    }

    @Override public void use(AbstractPlayer player, AbstractMonster target) {
        calculateCardDamage(target);
        if (type == CardType.ATTACK) hit(player, target, damage);
        deflect(player, false);
    }
}
