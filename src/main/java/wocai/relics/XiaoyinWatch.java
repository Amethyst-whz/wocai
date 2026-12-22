package wocai.relics;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireInstrumentPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.relics.AbstractRelic;
import com.megacrit.cardcrawl.relics.FrozenEye;
import com.megacrit.cardcrawl.relics.RunicDome;
import com.megacrit.cardcrawl.rooms.AbstractRoom;
import com.megacrit.cardcrawl.rooms.ShopRoom;
import com.megacrit.cardcrawl.screens.DrawPileViewScreen;
import com.megacrit.cardcrawl.ui.panels.DrawPilePanel;
import javassist.CannotCompileException;
import javassist.expr.ExprEditor;
import javassist.expr.MethodCall;

public class XiaoyinWatch extends SouvenirRelic {
    public static final String ID = "wocai:XiaoyinWatch";

    public XiaoyinWatch() { super(ID, RelicTier.SPECIAL, LandingSound.CLINK, SouvenirArt.WATCH); }
    @Override public AbstractRelic makeCopy() { return new XiaoyinWatch(); }

    // Persist the first shop floor in the normal save slot. Reopening that shop is allowed.
    @Override public void justEnteredRoom(AbstractRoom room) {
        if (room instanceof ShopRoom && counter < 0) setCounter(AbstractDungeon.floorNum);
    }

    @Override public void setCounter(int floor) {
        super.setCounter(floor);
        refreshText();
    }

    @Override public void renderCounter(SpriteBatch sb, boolean inTopPanel) { }
    @Override public String getUpdatedDescription() {
        return DESCRIPTIONS[0] + (counter < 0 ? DESCRIPTIONS[1] : "");
    }

    // Change only the display queries, never ownership, relic pools or the Dome's energy.
    public static boolean visible(AbstractPlayer p, String id) {
        if (p.hasRelic(ID)) {
            if (FrozenEye.ID.equals(id)) return true;
            if (RunicDome.ID.equals(id)) return false;
        }
        return p.hasRelic(id);
    }

    @SpirePatch(clz = DrawPileViewScreen.class, method = "open", paramtypez = {})
    @SpirePatch(clz = DrawPileViewScreen.class, method = "render")
    @SpirePatch(clz = DrawPilePanel.class, method = "render")
    @SpirePatch(clz = AbstractMonster.class, method = "render")
    @SpirePatch(clz = AbstractMonster.class, method = "renderTip")
    public static class Display {
        @SpireInstrumentPatch
        public static ExprEditor instrument() {
            return new ExprEditor() {
                @Override public void edit(MethodCall m) throws CannotCompileException {
                    if ("hasRelic".equals(m.getMethodName()) && AbstractPlayer.class.getName().equals(m.getClassName()))
                        m.replace("{ $_ = wocai.relics.XiaoyinWatch.visible($0, $1); }");
                }
            };
        }
    }
}
