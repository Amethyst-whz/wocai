package wocai.potions;

import basemod.BaseMod;
import basemod.abstracts.CustomSavable;
import com.evacipated.cardcrawl.modthespire.lib.SpireField;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireReturn;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.helpers.PotionHelper;
import com.megacrit.cardcrawl.potions.AbstractPotion;
import com.megacrit.cardcrawl.shop.ShopScreen;
import com.megacrit.cardcrawl.shop.StorePotion;
import java.util.ArrayList;
import wocai.enums.YeLinEnums;

public class AngelShop implements CustomSavable<Integer> {
    public static void register() {
        BaseMod.addPotion(GrayAngel.class, com.badlogic.gdx.graphics.Color.GRAY.cpy(), null, null, GrayAngel.ID, YeLinEnums.YELIN);
        BaseMod.addSaveField("wocai:AngelShopFloor", new AngelShop());
    }

    // Resolve by ID for saved potion slots without adding Black Angel to any random pool.
    @SpirePatch(clz = PotionHelper.class, method = "getPotion", paramtypez = {String.class})
    public static class Load {
        public static SpireReturn<AbstractPotion> Prefix(String id) {
            return BlackAngel.ID.equals(id) ? SpireReturn.Return(new BlackAngel()) : SpireReturn.Continue();
        }
    }

    // BaseMod's "potion <slot> <id>" checks the all-characters catalog before resolving an ID.
    // Normal run initialization uses all=false. Rarity-based generators pass a null class.
    @SpirePatch(clz = PotionHelper.class, method = "getPotions",
            paramtypez = {AbstractPlayer.PlayerClass.class, boolean.class})
    public static class Catalog {
        public static ArrayList<String> Postfix(ArrayList<String> result, AbstractPlayer.PlayerClass player, boolean all) {
            if (all && player != null && !result.contains(BlackAngel.ID)) result.add(BlackAngel.ID);
            return result;
        }
    }

    @SpirePatch(clz = AbstractPlayer.class, method = SpirePatch.CLASS)
    public static class Fields {
        public static SpireField<Integer> floor = new SpireField<>(() -> -1);
    }

    @Override public Integer onSave() {
        return AbstractDungeon.player == null ? -1 : Fields.floor.get(AbstractDungeon.player);
    }

    @Override public void onLoad(Integer floor) {
        if (AbstractDungeon.player != null) Fields.floor.set(AbstractDungeon.player, floor == null ? -1 : floor);
    }

    // Append before ShopScreen applies its normal ascension and relic price adjustments.
    @SpirePatch(clz = ShopScreen.class, method = "initPotions")
    public static class Stock {
        public static void Postfix(ShopScreen shop, ArrayList<StorePotion> ___potions) {
            AbstractPlayer p = AbstractDungeon.player;
            int floor = AbstractDungeon.floorNum;
            if (p == null || !AngelRules.offer(AbstractDungeon.actNum, floor, Fields.floor.get(p),
                    p.chosenClass == YeLinEnums.YELIN)) return;
            Fields.floor.set(p, floor);
            StorePotion item = new StorePotion(new BlackAngel(), ___potions.size(), shop);
            item.price = AngelRules.PRICE;
            ___potions.add(item);
        }
    }
}
