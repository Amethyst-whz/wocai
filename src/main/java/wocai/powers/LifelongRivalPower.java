package wocai.powers;

import com.megacrit.cardcrawl.actions.common.DrawCardAction;
import com.megacrit.cardcrawl.actions.common.GainEnergyAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import wocai.cards.DuelCard;

import java.util.List;

public class LifelongRivalPower extends DuelPower {
    public static final String POWER_ID = "wocai:LifelongRival";
    private boolean used;

    public LifelongRivalPower(AbstractCreature player) {
        super(POWER_ID, player, -1, "draw", PowerType.BUFF);
    }

    @Override public void atStartOfTurn() { used = false; }

    @Override public void onPlayCard(AbstractCard card, AbstractMonster target) {
        List<AbstractCard> history = AbstractDungeon.actionManager.cardsPlayedThisTurn;
        if (used || history.isEmpty()) return;
        AbstractCard last = history.get(history.size() - 1);
        if ((DuelCard.isYeLin(last) && DuelCard.isXiaoqin(card))
                || (DuelCard.isXiaoqin(last) && DuelCard.isYeLin(card))) {
            used = true;
            flash();
            addToBot(new DrawCardAction(1));
            addToBot(new GainEnergyAction(1));
        }
    }
}
