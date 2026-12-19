package wocai.powers;

import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.powers.AbstractPower;

abstract class DuelPower extends AbstractPower {
    DuelPower(String id, AbstractCreature player, int value, String region, PowerType kind) {
        ID = id;
        owner = player;
        amount = value;
        type = kind;
        name = CardCrawlGame.languagePack.getPowerStrings(ID).NAME;
        loadRegion(region);
        updateDescription();
    }

    @Override public void updateDescription() {
        String[] parts = CardCrawlGame.languagePack.getPowerStrings(ID).DESCRIPTIONS;
        description = parts.length == 1 ? parts[0] : parts[0] + amount + parts[1];
    }
}
