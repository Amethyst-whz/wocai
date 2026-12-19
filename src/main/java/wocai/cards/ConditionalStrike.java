package wocai.cards;

import com.megacrit.cardcrawl.monsters.AbstractMonster;

/** Conditional bonuses are part of the base hit, before Strength and multipliers. */
abstract class ConditionalStrike extends DuelCard {
    ConditionalStrike(String id, CardType type, CardRarity rarity, CardTarget target, int cost, boolean xiaoqin) {
        super(id, type, rarity, target, cost, xiaoqin);
    }

    protected abstract int extraDamage(AbstractMonster target);

    @Override public void applyPowers() { calculate(null, false); }

    @Override public void calculateCardDamage(AbstractMonster target) {
        // Area attacks pass a null target but still need every enemy's receive modifiers.
        calculate(target, isMultiDamage || target != null);
    }

    private void calculate(AbstractMonster target, boolean includeEnemies) {
        int normal = baseDamage;
        baseDamage += extraDamage(target);
        try {
            if (includeEnemies) super.calculateCardDamage(target);
            else super.applyPowers();
        } finally {
            baseDamage = normal;
        }
        isDamageModified = damage != normal;
    }
}
