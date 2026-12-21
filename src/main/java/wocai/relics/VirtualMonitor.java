package wocai.relics;

import basemod.abstracts.CustomCard;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.*;
import com.megacrit.cardcrawl.actions.utility.ScryAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.helpers.PowerTip;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.relics.AbstractRelic;
import com.megacrit.cardcrawl.rooms.AbstractRoom;
import java.util.ArrayList;

public class VirtualMonitor extends BaseRelic {
    public static final String ID = "wocai:VirtualMonitor";
    private static final int SPENT = -2;
    private int mode, turn;

    public VirtualMonitor() { super(ID, "example", RelicTier.SPECIAL, LandingSound.MAGICAL); }
    @Override public AbstractRelic makeCopy() { return new VirtualMonitor(); }
    @Override public String getUpdatedDescription() {
        if (counter == SPENT) return DESCRIPTIONS[2];
        if (AbstractDungeon.actNum < 3) return DESCRIPTIONS[0];
        return DESCRIPTIONS[1] + " NL " + DESCRIPTIONS[4] + " NL " + DESCRIPTIONS[6] + " NL " + DESCRIPTIONS[8];
    }

    @Override public void setCounter(int value) {
        super.setCounter(value);
        grayscale = value == SPENT;
        description = getUpdatedDescription();
        tips.clear();
        tips.add(new PowerTip(name, description));
        initializeTips();
    }

    @Override public void onEnterRoom(AbstractRoom room) { setCounter(counter); }
    @Override public void atPreBattle() {
        turn = 0;
        mode = SupportClock.openingMode(AbstractDungeon.actNum);
        if (counter != SPENT) setCounter(-1);
    }
    @Override public void onVictory() {
        if (counter != SPENT) counter = -1;
    }

    @Override public void atTurnStartPostDraw() {
        if (counter == SPENT) return;
        turn++;
        addToBot(new AbstractGameAction() {
            @Override public void update() {
                isDone = true;
                if (AbstractDungeon.getMonsters().areMonstersBasicallyDead()) return;
                if (mode >= 0) { support(); return; }
                ArrayList<AbstractCard> options = new ArrayList<>();
                for (int i = 0; i < 3; i++) options.add(new Choice(VirtualMonitor.this, i));
                AbstractDungeon.cardRewardScreen.chooseOneOpen(options);
            }
        });
    }

    private void support() {
        AbstractPlayer player = AbstractDungeon.player;
        if (mode == 0) {
            int living = 0, attacking = 0;
            for (AbstractMonster m : AbstractDungeon.getMonsters().monsters) {
                if (m.isDeadOrEscaped() || m.halfDead) continue;
                living++;
                if (m.intent.name().startsWith("ATTACK")) attacking++;
            }
            if (attacking == 0) return;
            flash();
            addToBot(new ScryAction(living));
            addToBot(new DrawCardAction(player, attacking));
        } else if (mode == 1) {
            counter = SupportClock.untilVolley(turn);
            if (counter != 0) return;
            flash();
            addToBot(new DamageAllEnemiesAction(player, DamageInfo.createDamageMatrix(30, true),
                    DamageInfo.DamageType.THORNS, AbstractGameAction.AttackEffect.FIRE));
        } else {
            counter = SupportClock.untilWarning(turn);
            if (counter != 0) return;
            flash();
            setCounter(SPENT);
            addToTop(new DamageRandomEnemyAction(new DamageInfo(player, 200, DamageInfo.DamageType.THORNS),
                    AbstractGameAction.AttackEffect.FIRE));
        }
    }

    // Choice-only UI. These buttons never enter a card pool or the player's deck.
    private static class Choice extends CustomCard {
        private final VirtualMonitor source;
        private final int option;

        Choice(VirtualMonitor source, int option) {
            super(VirtualMonitor.ID + option, source.DESCRIPTIONS[3 + 2 * option],
                    "wocai/images/cards/skill/default.png", -2, source.DESCRIPTIONS[4 + 2 * option],
                    CardType.SKILL, CardColor.COLORLESS, CardRarity.SPECIAL, CardTarget.NONE);
            this.source = source;
            this.option = option;
        }

        @Override public void onChoseThisOption() {
            if (source.mode >= 0) return;
            source.mode = option;
            source.support();
        }
        @Override public AbstractCard makeCopy() { return new Choice(source, option); }
        @Override public void use(AbstractPlayer player, AbstractMonster monster) { }
        @Override public void upgrade() { }
    }
}
