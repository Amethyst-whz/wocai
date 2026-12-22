package wocai.cards;

import basemod.abstracts.CustomCard;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.DrawCardAction;
import com.megacrit.cardcrawl.actions.common.GainBlockAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.potions.SmokeBomb;
import java.util.ArrayList;
import wocai.enums.YeLinEnums;
import wocai.powers.AmyOrders;
import wocai.powers.CalmAmyPower;

public class SafeExtraction extends DuelCard {
    public static final String ID = "wocai:SafeExtraction";
    private static final int GUARD = 10;

    public SafeExtraction() {
        super(ID, CardType.SKILL, CardRarity.RARE, CardTarget.SELF, 1, YeLinEnums.AMY);
        baseMagicNumber = magicNumber = 2;
        exhaust = true;
    }

    @Override public void use(AbstractPlayer player, AbstractMonster monster) {
        addToBot(CalmAmyPower.issue(player, AmyOrders.Kind.EXTRACT, GUARD));
        addToBot(new DrawCardAction(player, magicNumber));
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeMagicNumber(1);
    }

    private static String text(int i) {
        return CardCrawlGame.languagePack.getCardStrings(ID).EXTENDED_DESCRIPTION[i];
    }

    // onPlayCard runs before the second skill queues its effects. Defer the prompt until
    // those actions are on the queue, then check whether the encounter is still active.
    public static AbstractGameAction reward(int block) {
        return new AbstractGameAction() {
            @Override public void update() {
                isDone = true;
                addToBot(new Offer(block));
            }
        };
    }

    private static class Offer extends AbstractGameAction {
        private final int block;
        private boolean resolved;

        Offer(int block) { this.block = block; }

        @Override public void update() {
            isDone = true;
            AbstractPlayer p = AbstractDungeon.player;
            if (p.isDead || p.isEscaping || AbstractDungeon.getCurrRoom().isBattleOver
                    || AbstractDungeon.getMonsters().areMonstersBasicallyDead()) return;
            if (!new SmokeBomb().canUse()) {
                select(false);
                return;
            }
            ArrayList<AbstractCard> options = new ArrayList<>();
            options.add(new Choice(this, false));
            options.add(new Choice(this, true));
            AbstractDungeon.cardRewardScreen.chooseOneOpen(options);
        }

        void select(boolean escape) {
            if (resolved) return;
            resolved = true;
            AbstractPlayer p = AbstractDungeon.player;
            if (escape) {
                SmokeBomb smoke = new SmokeBomb();
                if (smoke.canUse()) {
                    smoke.use(p);
                    return;
                }
            }
            addToTop(new GainBlockAction(p, p, block));
        }
    }

    // UI buttons only. They cannot be played, drawn or added to the master deck.
    private static class Choice extends CustomCard {
        private final Offer offer;
        private final boolean escape;

        Choice(Offer offer, boolean escape) {
            super(SafeExtraction.ID + (escape ? "Escape" : "Guard"), text(escape ? 2 : 0),
                    "wocai/images/cards/skill/default.png", -2, String.format(text(escape ? 3 : 1), offer.block),
                    CardType.SKILL, CardColor.COLORLESS, CardRarity.SPECIAL, CardTarget.NONE);
            this.offer = offer;
            this.escape = escape;
        }

        @Override public void onChoseThisOption() { offer.select(escape); }
        @Override public AbstractCard makeCopy() { return new Choice(offer, escape); }
        @Override public void use(AbstractPlayer p, AbstractMonster m) {}
        @Override public void upgrade() {}
    }
}
