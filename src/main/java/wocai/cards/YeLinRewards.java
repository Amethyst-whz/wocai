package wocai.cards;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import wocai.characters.YeLin;

// Ye Lin currently shares the red card library with Ironclad.
@SpirePatch(clz = AbstractDungeon.class, method = "initializeCardPools")
public class YeLinRewards {
    public static void Postfix() {
        if (AbstractDungeon.player instanceof YeLin) return;
        AbstractDungeon.commonCardPool.removeCard(JustATip.ID);
        AbstractDungeon.srcCommonCardPool.removeCard(JustATip.ID);
        AbstractDungeon.uncommonCardPool.removeCard(AmyCommission.ID);
        AbstractDungeon.srcUncommonCardPool.removeCard(AmyCommission.ID);
        AbstractDungeon.uncommonCardPool.removeCard(PentosStrike.ID);
        AbstractDungeon.srcUncommonCardPool.removeCard(PentosStrike.ID);
        AbstractDungeon.commonCardPool.removeCard(RunawayMelon.ID);
        AbstractDungeon.srcCommonCardPool.removeCard(RunawayMelon.ID);
        AbstractDungeon.uncommonCardPool.removeCard(BloodBluff.ID);
        AbstractDungeon.srcUncommonCardPool.removeCard(BloodBluff.ID);
        AbstractDungeon.uncommonCardPool.removeCard(Backdoor.ID);
        AbstractDungeon.srcUncommonCardPool.removeCard(Backdoor.ID);
        AbstractDungeon.commonCardPool.removeCard(FlyingStone.ID);
        AbstractDungeon.srcCommonCardPool.removeCard(FlyingStone.ID);
        AbstractDungeon.commonCardPool.removeCard(SleeveDarts.ID);
        AbstractDungeon.srcCommonCardPool.removeCard(SleeveDarts.ID);
        AbstractDungeon.uncommonCardPool.removeCard(HugPillow.ID);
        AbstractDungeon.srcUncommonCardPool.removeCard(HugPillow.ID);
        AbstractDungeon.rareCardPool.removeCard(NamelessBullet.ID);
        AbstractDungeon.srcRareCardPool.removeCard(NamelessBullet.ID);
    }
}
