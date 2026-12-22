package wocai.relics;

import com.evacipated.cardcrawl.mod.stslib.relics.ClickableRelic;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.GameActionManager;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.relics.AbstractRelic;
import com.megacrit.cardcrawl.rooms.AbstractRoom;
import java.util.ArrayList;
import wocai.cards.Backdoor;
import wocai.cards.ResidentProgram;

public class PurpleHippo extends SouvenirRelic implements ClickableRelic {
    public static final String ID = "wocai:PurpleHippo";
    private boolean unlocked, used;

    public PurpleHippo() { super(ID, RelicTier.RARE, LandingSound.FLAT, SouvenirArt.HIPPO); }
    @Override public AbstractRelic makeCopy() { return new PurpleHippo(); }
    @Override public String getUpdatedDescription() { return DESCRIPTIONS[unlocked ? 1 : 0]; }

    private boolean complete(AbstractPlayer p) {
        return p != null && p.getRelic(ID) == this && p.hasRelic(XiaoyinWatch.ID)
                && p.masterDeck.findCardById(Backdoor.ID) != null
                && p.masterDeck.findCardById(ResidentProgram.ID) != null;
    }

    private void checkSet() {
        boolean ready = complete(AbstractDungeon.player);
        if (unlocked != ready) {
            unlocked = ready;
            refreshText();
            if (ready) flash();
        }
    }

    @Override public void atPreBattle() { used = false; checkSet(); }
    @Override public void onEquip() { checkSet(); }
    @Override public void update() {
        super.update();
        if (isObtained && hb.hovered) checkSet();
    }

    @Override public void onRightClick() {
        AbstractPlayer p = AbstractDungeon.player;
        GameActionManager manager = AbstractDungeon.actionManager;
        if (used || AbstractDungeon.isScreenUp || AbstractDungeon.currMapNode == null
                || !complete(p) || p.isDead || p.isEscaping || p.isEndingTurn || p.isDraggingCard
                || p.inSingleTargetMode || manager == null || manager.turnHasEnded
                || manager.phase != GameActionManager.Phase.WAITING_ON_USER
                || !manager.cardQueue.isEmpty() || !manager.isEmpty()) return;
        AbstractRoom room = AbstractDungeon.getCurrRoom();
        if (room.phase != AbstractRoom.RoomPhase.COMBAT || room.isBattleOver
                || room.monsters.areMonstersBasicallyDead()) return;
        used = true;
        flash();
        addToBot(new AbstractGameAction() {
            @Override public void update() {
                isDone = true;
                if (room != AbstractDungeon.getCurrRoom() || room.isBattleOver || !complete(p)) return;
                // Permit multi-phase enemies to die. Preserve their own boss callbacks, rewards
                // and the room's normal endBattle path (including the Black Angel obligation).
                room.cannotLose = false;
                for (AbstractMonster enemy : new ArrayList<>(room.monsters.monsters)) {
                    if (enemy.isDead || enemy.isDying || enemy.escaped || enemy.isEscaping) continue;
                    enemy.halfDead = false;
                    enemy.currentHealth = 0;
                    enemy.healthBarUpdatedEvent();
                    enemy.die();
                }
            }
        });
    }
}
