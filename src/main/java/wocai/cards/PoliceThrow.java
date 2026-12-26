package wocai.cards;

import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.ArtifactPower;
import com.megacrit.cardcrawl.powers.GainStrengthPower;
import com.megacrit.cardcrawl.powers.StrengthPower;
import wocai.enums.YeLinEnums;

public class PoliceThrow extends DuelCard {
    public static final String ID = "wocai:PoliceThrow";

    public PoliceThrow() {
        super(ID, CardType.ATTACK, CardRarity.UNCOMMON, CardTarget.ENEMY, 1, YeLinEnums.SHU_SHA);
        baseDamage = damage = 6;
        baseMagicNumber = magicNumber = 6;
    }

    @Override public void use(AbstractPlayer player, AbstractMonster target) {
        hit(player, target, damage);
        AbstractMonster enemy = target;
        final int loss = magicNumber;
        addToBot(new AbstractGameAction() {
            @Override public void update() {
                isDone = true;
                if (enemy == null || enemy.isDeadOrEscaped() || enemy.halfDead) return;
                if (!enemy.hasPower(ArtifactPower.POWER_ID))
                    addToTop(new ApplyPowerAction(enemy, player, new GainStrengthPower(enemy, loss), loss));
                addToTop(new ApplyPowerAction(enemy, player, new StrengthPower(enemy, -loss), -loss));
            }
        });
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeDamage(3);
    }
}
