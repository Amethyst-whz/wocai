package wocai.cards;

import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.unique.GamblingChipAction;
import com.megacrit.cardcrawl.actions.watcher.PressEndTurnButtonAction;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.EnergizedPower;

public class Blackout extends DuelCard {
    public Blackout() {
        super("wocai:Blackout", CardType.SKILL, CardRarity.UNCOMMON, CardTarget.SELF, 1, false);
        baseMagicNumber = magicNumber = 1;
        exhaust = true;
    }

    @Override public void use(AbstractPlayer player, AbstractMonster target) {
        // Check after this card has left the hand. Gambler's Brew queues its redraw on top.
        addToBot(new AbstractGameAction() {
            @Override public void update() {
                isDone = true;
                if (!player.hand.isEmpty()) addToTop(new GamblingChipAction(player, true));
            }
        });
        addToBot(new ApplyPowerAction(player, player, new EnergizedPower(player, magicNumber), magicNumber));
        addToBot(new PressEndTurnButtonAction());
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeMagicNumber(1);
    }
}
