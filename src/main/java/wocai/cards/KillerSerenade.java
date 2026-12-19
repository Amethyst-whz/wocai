package wocai.cards;

import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.ArtifactPower;
import com.megacrit.cardcrawl.powers.GainStrengthPower;
import com.megacrit.cardcrawl.powers.StrengthPower;
import com.megacrit.cardcrawl.powers.WeakPower;
import wocai.enums.YeLinEnums;

public class KillerSerenade extends DuelCard {
    public static final String ID = "wocai:KillerSerenade";

    public KillerSerenade() {
        super(ID, CardType.SKILL, CardRarity.UNCOMMON, CardTarget.ALL_ENEMY, 1, YeLinEnums.GONG_CAI_CAI);
        baseMagicNumber = magicNumber = 4;
        exhaust = true;
    }

    @Override public void use(AbstractPlayer player, AbstractMonster target) {
        for (AbstractMonster enemy : AbstractDungeon.getMonsters().monsters) {
            if (enemy.isDeadOrEscaped()) continue;
            // Artifact blocks the Strength loss first. Do not grant free Strength on expiry.
            addToBot(new ApplyPowerAction(enemy, player, new StrengthPower(enemy, -magicNumber), -magicNumber));
            if (!enemy.hasPower(ArtifactPower.POWER_ID))
                addToBot(new ApplyPowerAction(enemy, player, new GainStrengthPower(enemy, magicNumber), magicNumber));
            addToBot(new ApplyPowerAction(enemy, player, new WeakPower(enemy, 1, false), 1));
        }
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeMagicNumber(2);
    }
}
