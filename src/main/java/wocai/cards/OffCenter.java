package wocai.cards;

import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.AbstractPower;
import com.megacrit.cardcrawl.powers.ArtifactPower;
import wocai.enums.YeLinEnums;
import wocai.powers.AimPower;

public class OffCenter extends DuelCard implements AimCard {
    public static final String ID = "wocai:OffCenter";

    public OffCenter() {
        super(ID, CardType.SKILL, CardRarity.COMMON, CardTarget.ENEMY, 1, YeLinEnums.SHU_SHA);
        baseMagicNumber = magicNumber = 12;
    }

    private static int artifact(AbstractMonster enemy) {
        AbstractPower power = enemy.getPower(ArtifactPower.POWER_ID);
        return power == null ? 0 : power.amount;
    }

    @Override public void use(AbstractPlayer player, AbstractMonster enemy) {
        final int first = magicNumber;
        final int retry = upgraded ? 24 : 18;
        // Sample on resolution, not on card use: earlier queued debuffs may strip Artifact.
        addToBot(new AbstractGameAction() {
            @Override public void update() {
                isDone = true;
                if (enemy.isDeadOrEscaped() || enemy.halfDead) return;
                int before = artifact(enemy);
                if (before > 0) {
                    addToTop(new AbstractGameAction() {
                        @Override public void update() {
                            isDone = true;
                            if (!enemy.isDeadOrEscaped() && !enemy.halfDead && artifact(enemy) < before) {
                                addToTop(new ApplyPowerAction(enemy, player, new AimPower(enemy, retry), retry));
                            }
                        }
                    });
                }
                addToTop(new ApplyPowerAction(enemy, player, new AimPower(enemy, first), first));
            }
        });
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeMagicNumber(4);
        rawDescription = CardCrawlGame.languagePack.getCardStrings(ID).UPGRADE_DESCRIPTION;
        initializeDescription();
    }
}
