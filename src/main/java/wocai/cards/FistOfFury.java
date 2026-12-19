package wocai.cards;

import com.megacrit.cardcrawl.actions.watcher.PressEndTurnButtonAction;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import wocai.block.HuaJinBlock;

public class FistOfFury extends FaJinCombo {
    public FistOfFury() {
        super("wocai:FistOfFury", 1, 4, 8, 2);
    }

    @Override protected int comboBonus(AbstractMonster target) {
        AbstractPlayer player = AbstractDungeon.player;
        if (!canRelease(player)) return 0;
        int paid = super.comboBonus(target);
        return paid + Math.min(jinLimit() - paid, HuaJinBlock.previousAttackLoss(player));
    }

    @Override protected void deal(AbstractPlayer player, AbstractMonster target) {
        super.deal(player, target);
        addToBot(new PressEndTurnButtonAction());
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeDamage(1);
        upgradeMagicNumber(2);
    }
}
