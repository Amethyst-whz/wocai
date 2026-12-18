package wocai.cards;

import basemod.abstracts.CustomCard;
import com.megacrit.cardcrawl.actions.AbstractGameAction.AttackEffect;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.DamageAllEnemiesAction;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import wocai.enums.YeLinEnums;
import wocai.powers.CalmAmyPower;

public class PentosStrike extends CustomCard {
    public static final String ID = "wocai:PentosStrike";
    private static final CardStrings TEXT = CardCrawlGame.languagePack.getCardStrings(ID);

    public PentosStrike() {
        super(ID, TEXT.NAME, "wocai/images/cards/attack/default.png", 1, TEXT.DESCRIPTION,
                CardType.ATTACK, CardColor.RED, CardRarity.UNCOMMON, CardTarget.ALL_ENEMY);
        tags.add(YeLinEnums.AMY);
        baseDamage = damage = 14;
        isMultiDamage = true;
    }

    @Override public void use(AbstractPlayer player, AbstractMonster target) {
        addToBot(new DamageAllEnemiesAction(player, multiDamage, damageTypeForTurn, AttackEffect.BLUNT_HEAVY));
        addToBot(new ApplyPowerAction(player, player, new CalmAmyPower(player), CalmAmyPower.SKILLS));
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeDamage(4);
    }
}
