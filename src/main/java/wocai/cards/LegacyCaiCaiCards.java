package wocai.cards;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.helpers.CardLibrary;

/**
 * Restore retired card IDs from older saves. Missing IDs otherwise
 * turn into Madness on load. Keep these cards out of the library and all pools.
 */
@SpirePatch(clz = CardLibrary.class, method = "getCard", paramtypez = {String.class})
public final class LegacyCaiCaiCards {
    public static AbstractCard Postfix(AbstractCard __result, String key) {
        if (__result != null || key == null) return __result;
        switch (key) {
            case PincerAttack.ID: return new PincerAttack();
            case RoundTen.ID: return new RoundTen();
            case HeadOn.ID: return new HeadOn();
            case FanTheFlames.ID: return new FanTheFlames();
            case Uppercut.ID: return new Uppercut();
            case BackTraining.ID: return new BackTraining();
            case BalanceTraining.ID: return new BalanceTraining();
            case CopyHomework.ID: return new CopyHomework();
            case NinthPlanet.ID: return new NinthPlanet();
            case TakeCover.ID: return new TakeCover();
            case RecklessRush.ID: return new RecklessRush();
            case DisarmCounter.ID: return new DisarmCounter();
            case ReadMoves.ID: return new ReadMoves();
            case LightParry.ID: return new LightParry();
            case GuardVitals.ID: return new GuardVitals();
            case IronShoulder.ID: return new IronShoulder();
            case BorrowMomentum.ID: return new BorrowMomentum();
            default: return null;
        }
    }
}
