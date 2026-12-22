package wocai.relics;

import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.relics.AbstractRelic;
import wocai.block.HuaJinBlock;

public class PrototypeScarf extends YeLinRelic {
    public static final String ID = "wocai:PrototypeScarf";

    public PrototypeScarf() { super(ID, RelicTier.UNCOMMON, LandingSound.FLAT); }
    @Override public AbstractRelic makeCopy() { return new PrototypeScarf(); }
    @Override public void atPreBattle() { grayscale = false; }
    @Override public void onVictory() { grayscale = false; }

    @Override public void onPlayerEndTurn() {
        AbstractPlayer player = AbstractDungeon.player;
        if (grayscale || player.currentBlock > 0) return;
        for (AbstractMonster m : AbstractDungeon.getMonsters().monsters) {
            if (m.isDeadOrEscaped() || !m.intent.name().startsWith("ATTACK")) continue;
            grayscale = true;
            flash();
            addToBot(new HuaJinBlock(player, 12, false));
            return;
        }
    }
}
