package wocai.relics;

import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import wocai.enums.YeLinEnums;

// Ye Lin shares the red card color with the Ironclad, so gate on the actual character.
abstract class YeLinRelic extends BaseRelic {
    YeLinRelic(String id, RelicTier tier, LandingSound sound) {
        super(id, "example", tier, sound);
    }

    @Override public boolean canSpawn() {
        return AbstractDungeon.player != null && AbstractDungeon.player.chosenClass == YeLinEnums.YELIN
                && !AbstractDungeon.player.hasRelic(relicId);
    }

    @Override public String getUpdatedDescription() { return DESCRIPTIONS[0]; }
}
