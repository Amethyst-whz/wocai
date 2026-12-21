package wocai.cards;

import com.megacrit.cardcrawl.actions.AbstractGameAction.AttackEffect;
import com.megacrit.cardcrawl.actions.common.DamageAction;
import com.megacrit.cardcrawl.actions.common.DrawCardAction;
import com.megacrit.cardcrawl.actions.common.GainEnergyAction;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import wocai.enums.YeLinEnums;

public class MayICapture extends DuelCard {
    public static final String ID = "wocai:MayICapture";

    public MayICapture() {
        super(ID, CardType.ATTACK, CardRarity.COMMON, CardTarget.ENEMY, 1, YeLinEnums.GONG_CAI_CAI);
        baseDamage = damage = 6;
    }

    @Override public void use(AbstractPlayer player, AbstractMonster target) {
        DamageInfo info = new DamageInfo(player, damage, damageTypeForTurn);
        addToBot(new DamageAction(target, info, AttackEffect.BLUNT_LIGHT) {
            @Override public void update() {
                // Only credit a kill on the frame this hit actually took the enemy to zero.
                int before = target.currentHealth;
                super.update();
                if (before > 0 && target.currentHealth <= 0 && !target.halfDead) {
                    addToTop(new DrawCardAction(1));
                    addToTop(new GainEnergyAction(1));
                }
            }
        });
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeDamage(3);
    }
}
