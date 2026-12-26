package wocai.cards;

import com.megacrit.cardcrawl.actions.common.DrawCardAction;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import wocai.enums.YeLinEnums;
import wocai.powers.AimPower;

public class ChalkTip extends DuelCard implements AimCard {
    public static final String ID = "wocai:ChalkTip";

    public ChalkTip() {
        super(ID, CardType.ATTACK, CardRarity.COMMON, CardTarget.ENEMY, 0, YeLinEnums.SHU_SHA);
        baseDamage = damage = 4;
    }

    @Override public void use(AbstractPlayer player, AbstractMonster target) {
        boolean marked = target != null && target.hasPower(AimPower.POWER_ID);
        hit(player, target, damage);
        AimPower.mark(player, target, upgraded ? 5 : 3);
        if (marked) addToBot(new DrawCardAction(1));
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeDamage(2);
        rawDescription = com.megacrit.cardcrawl.core.CardCrawlGame.languagePack.getCardStrings(ID).UPGRADE_DESCRIPTION;
        initializeDescription();
    }
}
