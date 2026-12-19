package wocai.powers;

import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.powers.AbstractPower;

public class InstinctPower extends AbstractPower {
    public static final String POWER_ID = "wocai:Instinct";

    public InstinctPower(AbstractCreature player) {
        ID = POWER_ID;
        owner = player;
        name = CardCrawlGame.languagePack.getPowerStrings(ID).NAME;
        description = CardCrawlGame.languagePack.getPowerStrings(ID).DESCRIPTIONS[0];
        type = PowerType.BUFF;
        amount = -1;
        loadRegion("barricade");
    }
}
