package wocai.cards;

import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import wocai.enums.YeLinEnums;
import wocai.powers.CommanderAmyPower;

public class CommanderAmy extends DuelCard {
    public static final String ID = "wocai:CommanderAmy";

    public CommanderAmy() {
        super(ID, CardType.POWER, CardRarity.UNCOMMON, CardTarget.SELF, 1, YeLinEnums.AMY);
    }

    @Override public void use(AbstractPlayer player, AbstractMonster target) {
        addToBot(new ApplyPowerAction(player, player, new CommanderAmyPower(player), 1));
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeBaseCost(0);
    }
}
