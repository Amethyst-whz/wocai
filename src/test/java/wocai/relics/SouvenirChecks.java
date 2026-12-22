package wocai.relics;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.patcher.PostfixPatchInfo;
import java.awt.image.BufferedImage;
import java.util.HashSet;
import java.util.Set;
import javassist.ClassPool;
import javassist.CtClass;
import javassist.CtMethod;
import javassist.expr.ExprEditor;
import javassist.expr.FieldAccess;
import javassist.expr.MethodCall;
import javassist.expr.NewExpr;

public final class SouvenirChecks {
    private static void check(boolean value, String detail) {
        if (!value) throw new AssertionError(detail);
    }

    private static void verifyDisplay(String type, String... methods) throws Exception {
        CtClass c = ClassPool.getDefault().get("com.megacrit.cardcrawl." + type);
        for (String name : methods) {
            CtMethod m = c.getDeclaredMethod(name);
            m.instrument(XiaoyinWatch.Display.instrument());
            final int[] calls = {0};
            m.instrument(new ExprEditor() {
                @Override public void edit(MethodCall call) {
                    if (call.getClassName().equals("wocai.relics.XiaoyinWatch")
                            && call.getMethodName().equals("visible")) calls[0]++;
                }
            });
            check(calls[0] > 0, type + "." + name);
        }
        c.toBytecode();
    }

    // Exercise ModTheSpire's positional binding, including the private relics field.
    // Both init arguments erase to ArrayList, so checking only the descriptor misses a bad binding.
    private static void applyShopHook(CtClass shop, Class<?> type, boolean readsRelics) throws Exception {
        SpirePatch spec = type.getAnnotation(SpirePatch.class);
        CtMethod original = shop.getDeclaredMethod(spec.method());
        CtMethod patch = ClassPool.getDefault().get(type.getName()).getDeclaredMethod("Postfix");
        PostfixPatchInfo info = new PostfixPatchInfo(original, patch);
        info.setSpirePatch(spec);
        info.doPatch();
        if (readsRelics) {
            check(patch.getParameterTypes().length == original.getParameterTypes().length + 2,
                    "original arguments must precede ___relics in " + type.getName());
        }
    }

    private static void verifyBalloonStock() throws Exception {
        // Inspect the compiled classes without initializing the game's graphics or relic library.
        ClassPool pool = ClassPool.getDefault();
        final boolean[] shopTier = {false};
        pool.get(BlueBalloon.class.getName()).getDeclaredConstructors()[0].instrument(new ExprEditor() {
            @Override public void edit(FieldAccess field) {
                if (field.getClassName().equals("com.megacrit.cardcrawl.relics.AbstractRelic$RelicTier")
                        && field.getFieldName().equals("SHOP")) shopTier[0] = true;
            }
        });
        check(shopTier[0], "balloon must use the vanilla shop pool");
        pool.get(SouvenirShop.Stock.class.getName()).getDeclaredMethod("Postfix").instrument(new ExprEditor() {
            @Override public void edit(NewExpr expr) {
                check(!expr.getClassName().equals("com.megacrit.cardcrawl.shop.StoreRelic")
                                && !expr.getClassName().equals(BlueBalloon.class.getName()),
                        "no guaranteed balloon or extra relic slot");
            }
        });
    }

    public static void main(String[] args) throws Exception {
        verifyBalloonStock();
        check(SouvenirShop.BALLOON_PRICE == 5 && SouvenirShop.PROGRAM_PRICE == 50, "prices");
        check(SouvenirShop.offer(-1, 30, false) && SouvenirShop.offer(30, 30, false), "first shop and reload");
        check(!SouvenirShop.offer(30, 33, false) && !SouvenirShop.offer(30, 30, true), "not twice");
        CtClass shop = ClassPool.getDefault().get("com.megacrit.cardcrawl.shop.ShopScreen");
        for (String method : new String[]{"init", "applyDiscount", "setStartingCardPositions"})
            check(shop.getDeclaredMethods(method).length == 1, "shop hook " + method);
        check(shop.getDeclaredField("relics").getType().getName().equals("java.util.ArrayList"), "stock field");
        applyShopHook(shop, SouvenirShop.FixedPrices.class, true);
        applyShopHook(shop, SouvenirShop.Stock.class, true);
        applyShopHook(shop, SouvenirShop.Layout.class, false);
        shop.toBytecode();
        verifyDisplay("screens.DrawPileViewScreen", "open", "render");
        verifyDisplay("ui.panels.DrawPilePanel", "render");
        verifyDisplay("monsters.AbstractMonster", "render", "renderTip");
        check(SouvenirArt.stage(1) == 0 && SouvenirArt.stage(2) == 1 && SouvenirArt.stage(3) == 2
                && SouvenirArt.stage(4) == 2, "balloon");
        Set<Integer> variants = new HashSet<>();
        for (int icon = 0; icon < 5; icon++) {
            BufferedImage image = SouvenirArt.draw(icon, 128);
            int[] pixels = image.getRGB(0, 0, 128, 128, null, 0, 128);
            check(pixels[0] == 0 && variants.add(java.util.Arrays.hashCode(pixels)), "unique icons");
        }
        System.out.println("Watch display hooks, merchant slots, prices, stages and souvenir icons passed");
    }
}
