package wocai.cards;

import basemod.helpers.CardModifierManager;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

public class HeadOn extends ConditionalStrike {
    public static final String ID = "wocai:HeadOn";

    public HeadOn() {
        super(ID, CardType.ATTACK, CardRarity.COMMON, CardTarget.ENEMY, 2, false);
        baseDamage = damage = 14;
        baseMagicNumber = magicNumber = 4;
        CardModifierManager.addModifier(this, new OpeningStrike.NextLevel());
    }

    @Override protected int extraDamage(AbstractMonster target) {
        return target != null && target.getIntentBaseDmg() >= 0 ? magicNumber : 0;
    }

    @Override public void use(AbstractPlayer player, AbstractMonster target) {
        calculateCardDamage(target);
        addToBot(BerserkerMode.gain(player));
        hit(player, target, damage);
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeDamage(4);
        upgradeMagicNumber(1);
    }
}
