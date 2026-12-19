package wocai.cards;

import com.megacrit.cardcrawl.actions.common.DrawCardAction;
import com.megacrit.cardcrawl.actions.utility.ScryAction;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

public class ReadMoves extends DuelCard {
    public static final String ID = "wocai:ReadMoves";

    public ReadMoves() {
        super(ID, CardType.SKILL, CardRarity.UNCOMMON, CardTarget.SELF, 1, false);
        baseMagicNumber = magicNumber = 2;
    }

    @Override public void use(AbstractPlayer player, AbstractMonster target) {
        addToBot(new ScryAction(2));
        addToBot(new DrawCardAction(magicNumber));
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeMagicNumber(1);
    }
}
