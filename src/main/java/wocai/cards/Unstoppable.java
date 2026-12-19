package wocai.cards;

import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import wocai.powers.UnstoppablePower;

public class Unstoppable extends DuelCard {
    public static final String ID = "wocai:Unstoppable";

    public Unstoppable() {
        super(ID, CardType.POWER, CardRarity.RARE, CardTarget.SELF, 1, false);
        baseMagicNumber = magicNumber = 4;
    }

    @Override public void use(AbstractPlayer player, AbstractMonster target) {
        addToBot(new ApplyPowerAction(player, player, new UnstoppablePower(player, magicNumber), magicNumber));
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeMagicNumber(2);
    }
}
