package wocai.cards;

import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.DrawCardAction;
import com.megacrit.cardcrawl.actions.common.DamageAllEnemiesAction;
import com.megacrit.cardcrawl.actions.AbstractGameAction.AttackEffect;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.WeakPower;

public class QuickChop extends DuelCard {
    public static final String ID = "wocai:QuickChop";

    public QuickChop() {
        super(ID, CardType.ATTACK, CardRarity.COMMON, CardTarget.ALL_ENEMY, 0, true);
        isMultiDamage = true;
        baseDamage = damage = 4;
    }

    @Override public void use(AbstractPlayer player, AbstractMonster target) {
        addToBot(new DamageAllEnemiesAction(player, multiDamage, damageTypeForTurn, AttackEffect.SLASH_HORIZONTAL));
        for (AbstractMonster enemy : AbstractDungeon.getMonsters().monsters) {
            if (!enemy.isDeadOrEscaped() && !enemy.halfDead)
                addToBot(new ApplyPowerAction(enemy, player, new WeakPower(enemy, 1, false), 1));
        }
        addToBot(new DrawCardAction(1));
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeDamage(2);
    }
}
