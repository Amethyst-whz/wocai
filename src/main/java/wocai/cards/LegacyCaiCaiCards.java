package wocai.cards;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.helpers.CardLibrary;

/**
 * Restore an explicit card ID from a run started on 3c9ef83. Missing IDs otherwise
 * turn into Madness on load. Keep these cards out of the library and all pools.
 */
@SpirePatch(clz = CardLibrary.class, method = "getCard", paramtypez = {String.class})
public final class LegacyCaiCaiCards {
    public static AbstractCard Postfix(AbstractCard __result, String key) {
        if (__result != null || key == null) return __result;
        switch (key) {
            case BalanceTraining.ID: return new BalanceTraining();
            case CopyHomework.ID: return new CopyHomework();
            case NinthPlanet.ID: return new NinthPlanet();
            case TakeCover.ID: return new TakeCover();
            default: return null;
        }
    }
}
