package wocai.cards;

import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.GameActionManager;
import com.megacrit.cardcrawl.actions.common.DrawCardAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

import java.util.ArrayList;

public class Blackout extends DuelCard {
    public Blackout() {
        super("wocai:Blackout", CardType.SKILL, CardRarity.UNCOMMON, CardTarget.SELF, 1, false);
        exhaust = true;
    }

    @Override public void use(AbstractPlayer player, AbstractMonster target) {
        addToBot(BerserkerMode.gain(player));
        addToBot(new AbstractGameAction() {
            @Override public void update() {
                isDone = true;
                int count = 0;
                // Discard triggers can change the hand. Do not discard newly drawn cards.
                for (AbstractCard card : new ArrayList<>(player.hand.group)) {
                    if (card.type == CardType.ATTACK || !player.hand.contains(card)) continue;
                    player.hand.moveToDiscardPile(card);
                    card.triggerOnManualDiscard();
                    GameActionManager.incrementDiscard(false);
                    count++;
                }
                if (count > 0) addToTop(new DrawCardAction(player, count));
            }
        });
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeBaseCost(0);
    }
}
