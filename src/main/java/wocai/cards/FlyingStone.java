package wocai.cards;

import basemod.abstracts.CustomCard;
import com.megacrit.cardcrawl.actions.AbstractGameAction.AttackEffect;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.DamageAction;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.ArtifactPower;
import com.megacrit.cardcrawl.powers.GainStrengthPower;
import com.megacrit.cardcrawl.powers.StrengthPower;

public class FlyingStone extends CustomCard {
    public static final String ID = "wocai:FlyingStone";
    private static final CardStrings TEXT = CardCrawlGame.languagePack.getCardStrings(ID);

    public FlyingStone() {
        super(ID, TEXT.NAME, "wocai/images/cards/attack/default.png", 0, TEXT.DESCRIPTION,
                CardType.ATTACK, CardColor.RED, CardRarity.COMMON, CardTarget.ENEMY);
        tags.add(wocai.enums.YeLinEnums.SHU_SHA);
        baseDamage = 3;
        baseMagicNumber = magicNumber = 1;
    }

    @Override public void use(AbstractPlayer player, AbstractMonster target) {
        addToBot(new DamageAction(target, new DamageInfo(player, damage, damageTypeForTurn),
                AttackEffect.BLUNT_LIGHT));
        if (target.getIntentBaseDmg() < 0) return;
        addToBot(new ApplyPowerAction(target, player, new StrengthPower(target, -magicNumber), -magicNumber));
        // Match Piercing Wail: Artifact blocks the loss, so don't grant free Strength.
        if (!target.hasPower(ArtifactPower.POWER_ID)) {
            addToBot(new ApplyPowerAction(target, player, new GainStrengthPower(target, magicNumber), magicNumber));
        }
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeDamage(2);
        upgradeMagicNumber(1);
        initializeDescription();
    }
}
