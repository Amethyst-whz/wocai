package wocai.cards;

import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import wocai.powers.InstinctPower;

public class Instinct extends DuelCard {
    public static final String ID = "wocai:Instinct";

    public Instinct() {
        super(ID, CardType.POWER, CardRarity.RARE, CardTarget.SELF, 2, false);
    }

    @Override public void use(AbstractPlayer player, AbstractMonster target) {
        if (!player.hasPower(InstinctPower.POWER_ID))
            addToBot(new ApplyPowerAction(player, player, new InstinctPower(player)));
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeBaseCost(1);
    }
}
