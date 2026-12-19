package wocai.block;

import com.evacipated.cardcrawl.modthespire.lib.SpireInstrumentPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.megacrit.cardcrawl.actions.GameActionManager;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import javassist.CannotCompileException;
import javassist.expr.ExprEditor;
import javassist.expr.MethodCall;
import wocai.powers.InstinctPower;

/** Only intervene in the vanilla turn-start discard, after Barricade and Blur checks. */
@SpirePatch(clz = GameActionManager.class, method = "getNextAction")
public class RetainHuaJin {
    @SpireInstrumentPatch
    public static ExprEditor Instrument() {
        return new ExprEditor() {
            @Override public void edit(MethodCall call) throws CannotCompileException {
                if (!"loseBlock".equals(call.getMethodName())
                        || !AbstractPlayer.class.getName().equals(call.getClassName())) return;
                if ("()V".equals(call.getSignature()))
                    call.replace("{ if (!wocai.block.RetainHuaJin.retain($0, $0.currentBlock)) $proceed($$); }");
                else if ("(I)V".equals(call.getSignature()))
                    call.replace("{ if (!wocai.block.RetainHuaJin.retain($0, $1)) $proceed($$); }");
            }
        };
    }

    public static boolean retain(AbstractPlayer player, int requested) {
        HuaJinCounter counter = HuaJinBlock.Fields.history.get(player);
        if (counter == null || counter.remaining() == 0 || !player.hasPower(InstinctPower.POWER_ID)) return false;
        int ordinary = counter.turnStartLoss(player.currentBlock, requested);
        if (ordinary > 0) {
            counter.clearingOrdinary = true;
            try {
                player.loseBlock(ordinary);
            } finally {
                counter.clearingOrdinary = false;
            }
        }
        return true;
    }
}
