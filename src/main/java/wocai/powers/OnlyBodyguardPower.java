package wocai.powers;

import com.megacrit.cardcrawl.characters.AbstractPlayer;

public class OnlyBodyguardPower extends DuelPower {
    public static final String POWER_ID = "wocai:OnlyBodyguard";

    public OnlyBodyguardPower(AbstractPlayer player, int block) {
        super(POWER_ID, player, block, "barricade", PowerType.BUFF);
    }
}
