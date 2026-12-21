package wocai.events;

import basemod.abstracts.CustomSavable;
import com.evacipated.cardcrawl.modthespire.lib.SpireField;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import wocai.relics.YeLin_Relic;

/** Taking back the toy closes this route even if the relic is traded later. */
public class ToyChoice implements CustomSavable<Boolean> {
    @SpirePatch(clz = AbstractPlayer.class, method = SpirePatch.CLASS)
    public static class Fields {
        public static SpireField<Boolean> taken = new SpireField<>(() -> false);
    }

    public static boolean available() {
        AbstractPlayer p = AbstractDungeon.player;
        return p != null && !Fields.taken.get(p) && !p.hasRelic(YeLin_Relic.ID);
    }

    public static void take() {
        Fields.taken.set(AbstractDungeon.player, true);
    }

    @Override public Boolean onSave() {
        return AbstractDungeon.player != null && !available();
    }

    @Override public void onLoad(Boolean data) {
        if (AbstractDungeon.player != null)
            Fields.taken.set(AbstractDungeon.player, Boolean.TRUE.equals(data));
    }
}
