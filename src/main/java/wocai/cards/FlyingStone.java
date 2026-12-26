package wocai.cards;

import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.ArtifactPower;
import com.megacrit.cardcrawl.powers.GainStrengthPower;
import com.megacrit.cardcrawl.powers.StrengthPower;
import wocai.enums.YeLinEnums;
import wocai.powers.AimPower;
import wocai.powers.AttackHistory;

public class FlyingStone extends DuelCard {
    public static final String ID = "wocai:FlyingStone";

    public FlyingStone() {
        super(ID, CardType.SKILL, CardRarity.COMMON, CardTarget.ENEMY, 0, YeLinEnums.SHU_SHA);
        baseMagicNumber = magicNumber = 3;
    }

    @Override public void use(AbstractPlayer player, AbstractMonster enemy) {
        AimPower.mark(player, enemy, magicNumber + (AttackHistory.count() > 0 ? 4 : 0));
        if (enemy.getIntentBaseDmg() < 0) return;
        final int loss = upgraded ? 2 : 1;
        // The mark may have just consumed the last Artifact. Check only after it resolves.
        addToBot(new AbstractGameAction() {
            @Override public void update() {
                isDone = true;
                if (enemy.isDeadOrEscaped() || enemy.halfDead) return;
                if (!enemy.hasPower(ArtifactPower.POWER_ID)) {
                    addToTop(new ApplyPowerAction(enemy, player, new GainStrengthPower(enemy, loss), loss));
                }
                addToTop(new ApplyPowerAction(enemy, player, new StrengthPower(enemy, -loss), -loss));
            }
        });
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeMagicNumber(2);
        rawDescription = com.megacrit.cardcrawl.core.CardCrawlGame.languagePack.getCardStrings(ID).UPGRADE_DESCRIPTION;
        initializeDescription();
    }
}
