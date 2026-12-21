package wocai.cards;

import com.megacrit.cardcrawl.actions.AbstractGameAction.AttackEffect;
import com.megacrit.cardcrawl.actions.common.DamageAllEnemiesAction;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import wocai.enums.YeLinEnums;

public class WindmillKick extends DuelCard {
    public WindmillKick() {
        super("wocai:WindmillKick", CardType.ATTACK, CardRarity.UNCOMMON, CardTarget.ALL_ENEMY, 2, YeLinEnums.XIONG_YAO_YUE);
        baseDamage = damage = 4;
        isMultiDamage = true;
    }

    @Override public void use(AbstractPlayer player, AbstractMonster target) {
        for (int hit = 0; hit < 3; hit++) {
            addToBot(new DamageAllEnemiesAction(player, multiDamage.clone(), damageTypeForTurn, AttackEffect.SLASH_HORIZONTAL));
        }
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeDamage(1);
    }
}
