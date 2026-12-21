package wocai.cards;

import com.megacrit.cardcrawl.actions.unique.GreedAction;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import wocai.enums.YeLinEnums;

public class OneCredit extends DuelCard {
    public OneCredit() {
        super("wocai:OneCredit", CardType.ATTACK, CardRarity.COMMON, CardTarget.ENEMY, 1, YeLinEnums.XIONG_YAO_YUE);
        baseDamage = damage = 9;
        baseMagicNumber = magicNumber = 15;
        exhaust = true;
    }

    @Override public void use(AbstractPlayer player, AbstractMonster target) {
        addToBot(new GreedAction(target, new DamageInfo(player, damage, damageTypeForTurn), magicNumber));
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeDamage(3);
        upgradeMagicNumber(5);
    }
}
