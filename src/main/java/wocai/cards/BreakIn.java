package wocai.cards;

import com.megacrit.cardcrawl.actions.common.RemoveAllBlockAction;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import wocai.enums.YeLinEnums;
import wocai.powers.CalmAmyPower;

public class BreakIn extends DuelCard {
    public static final String ID = "wocai:BreakIn";

    public BreakIn() {
        super(ID, CardType.ATTACK, CardRarity.UNCOMMON, CardTarget.ENEMY, 2, YeLinEnums.AMY);
        baseDamage = damage = 15;
    }

    private int previousCost = -1;
    private boolean previousModified;

    private void refreshCost(AbstractPlayer player) {
        boolean discount = CalmAmyPower.discounted(player);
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
        addToBot(new RemoveAllBlockAction(target, player));
        hit(player, target, damage);
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeDamage(5);
    }
}
