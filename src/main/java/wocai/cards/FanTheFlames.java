package wocai.cards;

import com.megacrit.cardcrawl.actions.common.DrawCardAction;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

public class FanTheFlames extends DuelCard {
    public static final String ID = "wocai:FanTheFlames";

    public FanTheFlames() {
        super(ID, CardType.SKILL, CardRarity.UNCOMMON, CardTarget.SELF, 0, false);
        baseMagicNumber = magicNumber = 1;
        exhaust = true;
    }

    @Override public void use(AbstractPlayer player, AbstractMonster target) {
        addToBot(BerserkerMode.gain(player));
        addToBot(new DrawCardAction(magicNumber));
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeMagicNumber(1);
    }
}
