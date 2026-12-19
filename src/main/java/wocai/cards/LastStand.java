package wocai.cards;

import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import wocai.powers.BerserkerModePower;
import wocai.powers.BerserkerRules;

public class LastStand extends DuelCard {
    private int previousCost = -1;
    private boolean previousModified;

    public LastStand() {
        super("wocai:LastStand", CardType.ATTACK, CardRarity.UNCOMMON, CardTarget.ENEMY, 2, false);
        baseDamage = damage = 4;
    }

    private void refreshCost(AbstractPlayer player) {
        boolean discount = player != null && BerserkerRules.desperate(
                BerserkerModePower.level(player), player.currentHealth, player.maxHealth);
        // Never raise a zero cost or undo a later cost change from another effect.
        if (previousCost >= 0 && costForTurn != 1) previousCost = -1;
        if (discount && costForTurn > 1) {
            previousCost = costForTurn;
            previousModified = isCostModifiedForTurn;
            setCostForTurn(1);
        } else if (!discount && previousCost >= 0) {
            costForTurn = previousCost;
            isCostModifiedForTurn = previousModified;
            previousCost = -1;
        }
    }

    @Override public void applyPowers() {
        refreshCost(AbstractDungeon.player);
        super.applyPowers();
    }

    @Override public boolean canUse(AbstractPlayer player, AbstractMonster target) {
        refreshCost(player);
        return super.canUse(player, target);
    }

    @Override public void triggerOnGlowCheck() {
        refreshCost(AbstractDungeon.player);
    }

    @Override public void resetAttributes() {
        previousCost = -1;
        super.resetAttributes();
    }

    @Override public void use(AbstractPlayer player, AbstractMonster target) {
        for (int i = 0; i < 4; i++) hit(player, target, damage);
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeDamage(1);
    }
}
