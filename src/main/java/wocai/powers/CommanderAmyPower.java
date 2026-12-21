package wocai.powers;

import com.megacrit.cardcrawl.characters.AbstractPlayer;

public class CommanderAmyPower extends DuelPower {
    public static final String POWER_ID = "wocai:CommanderAmy";

    public CommanderAmyPower(AbstractPlayer player) {
        super(POWER_ID, player, 1, "draw", PowerType.BUFF);
    }

    @Override public void atStartOfTurn() {
        flash();
        for (int i = 0; i < amount; i++)
            addToBot(CalmAmyPower.issue((AbstractPlayer) owner, AmyOrders.Kind.TEAM, 1));
    }
}
