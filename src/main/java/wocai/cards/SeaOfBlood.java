package wocai.cards;

import com.megacrit.cardcrawl.actions.common.LoseHPAction;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

public class SeaOfBlood extends DuelCard {
    public static final String ID = "wocai:SeaOfBlood";

    public SeaOfBlood() {
        super(ID, CardType.SKILL, CardRarity.UNCOMMON, CardTarget.SELF, 1, false);
        baseMagicNumber = magicNumber = 3;
        exhaust = true;
    }

    @Override public void use(AbstractPlayer player, AbstractMonster target) {
        addToBot(new LoseHPAction(player, player, magicNumber));
        addToBot(BerserkerMode.gain(player));
        addToBot(BerserkerMode.gain(player));
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeMagicNumber(-2);
    }
}
