package wocai.cards;

import basemod.BaseMod;
import com.evacipated.cardcrawl.modthespire.lib.*;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.AbstractCard.CardRarity;
import com.megacrit.cardcrawl.cards.CardGroup;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.events.city.TheLibrary;
import com.megacrit.cardcrawl.neow.NeowReward;
import javassist.CtBehavior;
import wocai.WocaiMod;
import wocai.characters.YeLin;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static com.megacrit.cardcrawl.cards.AbstractCard.CardRarity.*;

@SpirePatch(clz = AbstractDungeon.class, method = "initializeCardPools")
public class YeLinRewards {
    private static final Map<String, AbstractCard> rewards = new LinkedHashMap<>();

    public static void register(AbstractCard card) {
        BaseMod.addCard(card);
        rewards.put(card.cardID, card);
    }

    // Sample the registered rewards only. Event and generated cards may carry the same tag.
    public static List<AbstractCard> upgradedPair(AbstractCard.CardTags tag) {
        List<AbstractCard> pool = new ArrayList<>();
        for (AbstractCard card : rewards.values()) {
            if (card.hasTag(tag)) pool.add(card);
        }
        List<AbstractCard> result = new ArrayList<>(2);
        while (!pool.isEmpty() && result.size() < 2) {
            int index = AbstractDungeon.cardRandomRng.random(pool.size() - 1);
            AbstractCard copy = pool.remove(index).makeCopy();
            copy.upgrade();
            result.add(copy);
        }
        return result;
    }

    // Keep red rendering without putting Ironclad cards in Ye Lin's live or source pools.
    public static void Postfix() {
        boolean yeLin = AbstractDungeon.player instanceof YeLin;
        restrict(AbstractDungeon.commonCardPool, COMMON, yeLin);
        restrict(AbstractDungeon.srcCommonCardPool, COMMON, yeLin);
        restrict(AbstractDungeon.uncommonCardPool, UNCOMMON, yeLin);
        restrict(AbstractDungeon.srcUncommonCardPool, UNCOMMON, yeLin);
        restrict(AbstractDungeon.rareCardPool, RARE, yeLin);
        restrict(AbstractDungeon.srcRareCardPool, RARE, yeLin);
        if (yeLin) WocaiMod.logger.info("YeLin rewards (exclusive): common "
                + AbstractDungeon.commonCardPool.group.size() + ", uncommon "
                + AbstractDungeon.uncommonCardPool.group.size() + ", rare "
                + AbstractDungeon.rareCardPool.group.size());
    }

    private static void restrict(CardGroup pool, CardRarity rarity, boolean yeLin) {
        if (!yeLin) {
            pool.group.removeIf(card -> rewards.containsKey(card.cardID));
            return;
        }
        pool.group.clear();
        for (AbstractCard card : rewards.values()) {
            if (card.rarity == rarity) pool.addToBottom(card);
        }
    }

    private static AbstractCard unused(List<AbstractCard> offered, CardRarity rarity) {
        outer: for (AbstractCard candidate : rewards.values()) {
            if (rarity != null && candidate.rarity != rarity) continue;
            for (AbstractCard card : offered) {
                if (candidate.cardID.equals(card.cardID)) continue outer;
            }
            return candidate;
        }
        return null;
    }

    // Fallback when a pick would exhaust a rarity, including expanded reward screens.
    static CardRarity available(CardRarity requested, List<AbstractCard> offered) {
        if (unused(offered, requested) != null) return requested;
        if (unused(offered, UNCOMMON) != null) return UNCOMMON;
        if (unused(offered, COMMON) != null) return COMMON;
        return RARE;
    }

    public static class RaritySwitch extends SpireInsertLocator {
        @Override public int[] Locate(CtBehavior method) throws Exception {
            return LineFinder.findInOrder(method, new Matcher.MethodCallMatcher(CardRarity.class, "ordinal"));
        }
    }

    @SpirePatch(clz = AbstractDungeon.class, method = "getRewardCards")
    public static class CombatChoices {
        @SpireInsertPatch(locator = RaritySwitch.class, localvars = {"rarity", "retVal"})
        public static void Insert(@ByRef CardRarity[] rarity, ArrayList<AbstractCard> retVal) {
            if (AbstractDungeon.player instanceof YeLin && !AbstractDungeon.player.hasRelic("PrismaticShard")) {
                rarity[0] = available(rarity[0], retVal);
            }
        }
    }

    @SpirePatch(clz = NeowReward.class, method = "getRewardCards")
    public static class NeowChoices {
        @SpireInsertPatch(locator = RaritySwitch.class, localvars = {"rarity", "retVal"})
        public static void Insert(NeowReward reward, boolean rareOnly, @ByRef CardRarity[] rarity,
                                  ArrayList<AbstractCard> retVal) {
            if (AbstractDungeon.player instanceof YeLin) rarity[0] = available(rarity[0], retVal);
        }
    }

    @SpirePatch(clz = TheLibrary.class, method = "buttonEffect")
    public static class LibraryChoices {
        // The Library normally requests 20 distinct cards. Keep its upgrade/preview callbacks.
        @SpireInsertPatch(locator = BeforeDuplicateCheck.class, localvars = {"group", "card", "i"})
        public static void Insert(TheLibrary event, int button, CardGroup group,
                                  @ByRef AbstractCard[] card, @ByRef int[] i) {
            if (!(AbstractDungeon.player instanceof YeLin) || rewards.size() >= 20) return;
            i[0] = 20 - rewards.size() + group.group.size();
            if (group.findCardById(card[0].cardID) != null) {
                AbstractCard fallback = unused(group.group, null);
                if (fallback != null) card[0] = fallback.makeCopy();
            }
        }

        public static class BeforeDuplicateCheck extends SpireInsertLocator {
            @Override public int[] Locate(CtBehavior method) throws Exception {
                return LineFinder.findInOrder(method, new Matcher.MethodCallMatcher(ArrayList.class, "iterator"));
            }
        }
    }
}
