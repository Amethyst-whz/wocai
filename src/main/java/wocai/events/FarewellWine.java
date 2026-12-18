package wocai.events;

import com.evacipated.cardcrawl.modthespire.lib.*;
import com.megacrit.cardcrawl.audio.MusicMaster;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.events.AbstractImageEvent;
import com.megacrit.cardcrawl.events.GenericEventDialog;
import com.megacrit.cardcrawl.localization.EventStrings;
import com.megacrit.cardcrawl.rooms.AbstractRoom;
import com.megacrit.cardcrawl.rooms.EventRoom;
import com.megacrit.cardcrawl.rooms.TreasureRoomBoss;
import com.megacrit.cardcrawl.screens.DeathScreen;
import com.megacrit.cardcrawl.ui.buttons.ProceedButton;
import javassist.CtBehavior;
import wocai.credit.CreditAccount;
import wocai.credit.CreditAccount.Outcome;
import wocai.credit.CreditSave;

public class FarewellWine extends AbstractImageEvent {
    public static final String ID = "wocai:FarewellWine";
    private static final EventStrings TEXT = CardCrawlGame.languagePack.getEventString(ID);
    private final AbstractRoom treasure;
    private final boolean failed;
    private boolean finished;

    private FarewellWine(AbstractRoom treasure, CreditAccount account) {
        super(TEXT.NAME, account.outcome() == Outcome.DEFAULTED
                ? TEXT.DESCRIPTIONS[0] + account.debt() + TEXT.DESCRIPTIONS[1]
                : TEXT.DESCRIPTIONS[account.outcome() == Outcome.REPAID ? 2 : 3],
                "wocai/images/events/farewell.png");
        this.treasure = treasure;
        failed = account.outcome() == Outcome.DEFAULTED;
        imageEventText.setDialogOption(TEXT.OPTIONS[failed ? 0 : account.outcome() == Outcome.REPAID ? 1 : 2]);
    }

    @Override protected void buttonEffect(int choice) {
        if (finished) return;
        finished = true;
        logMetric(ID, failed ? "FiveMillion" : "ReturnCard");
        CreditSave.close();
        GenericEventDialog.hide();
        dispose();
        AbstractDungeon.currMapNode.room = treasure;
        AbstractDungeon.overlayMenu.proceedButton.hide();
        if (failed) {
            // Default ends the run directly. It is not damage and cannot trigger a revive.
            AbstractDungeon.player.isDead = true;
            AbstractDungeon.player.currentHealth = 0;
            AbstractDungeon.deathScreen = new DeathScreen(AbstractDungeon.getMonsters());
        } else {
            // Resume exactly the tail of ProceedButton.goToNextDungeon, not the
            // skipped-relic metrics and Calling Bell prompt that already ran.
            CardCrawlGame.music.fadeOutBGM();
            CardCrawlGame.music.fadeOutTempBGM();
            AbstractDungeon.fadeOut();
            AbstractDungeon.isDungeonBeaten = true;
        }
    }

    @SpirePatch(clz = ProceedButton.class, method = "goToNextDungeon")
    public static class BeforeDeparture {
        @SpireInsertPatch(locator = Departure.class)
        public static SpireReturn<Void> Insert(ProceedButton button, AbstractRoom room) {
            CreditAccount account = CreditSave.current();
            if (account == null || !account.due(AbstractDungeon.actNum)
                    || !(room instanceof TreasureRoomBoss)) return SpireReturn.Continue();

            CreditSave.collect(AbstractDungeon.player);
            AbstractDungeon.previousScreen = null;
            if (AbstractDungeon.isScreenUp) AbstractDungeon.closeCurrentScreen();
            button.hide();
            // Use a real event dialog without entering another floor or rolling a random event.
            EventRoom epilogue = new EventRoom();
            epilogue.event = new FarewellWine(room, account);
            AbstractDungeon.currMapNode.room = epilogue;
            AbstractDungeon.rs = AbstractDungeon.RenderScene.EVENT;
            return SpireReturn.Return();
        }
    }

    public static class Departure extends SpireInsertLocator {
        @Override public int[] Locate(CtBehavior method) throws Exception {
            return LineFinder.findInOrder(method, new Matcher.MethodCallMatcher(MusicMaster.class, "fadeOutBGM"));
        }
    }
}
