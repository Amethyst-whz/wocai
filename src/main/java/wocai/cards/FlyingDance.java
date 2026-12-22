package wocai.cards;

import com.evacipated.cardcrawl.modthespire.lib.*;
import com.megacrit.cardcrawl.actions.GameActionManager;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import javassist.CtBehavior;

public class FlyingDance extends ConditionalStrike {
    public static final String ID = "wocai:FlyingDance";

    public FlyingDance() {
        super(ID, CardType.ATTACK, CardRarity.RARE, CardTarget.ENEMY, 1, true);
        baseDamage = damage = 9;
        baseMagicNumber = magicNumber = 2;
        exhaust = true;
    }

    @Override protected int extraDamage(AbstractMonster target) {
        AbstractPlayer p = AbstractDungeon.player;
        if (p == null || AbstractDungeon.currMapNode == null || AbstractDungeon.getCurrRoom() == null
                || AbstractDungeon.getCurrRoom().phase != com.megacrit.cardcrawl.rooms.AbstractRoom.RoomPhase.COMBAT)
            return 0;
        return Counter.hits.get(p).bonus(GameActionManager.turn, magicNumber);
    }

    @Override public void use(AbstractPlayer player, AbstractMonster monster) {
        hit(player, monster, damage);
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeDamage(3);
        upgradeMagicNumber(1);
    }

    @SpirePatch(clz = AbstractPlayer.class, method = SpirePatch.CLASS)
    public static class Counter {
        public static SpireField<DanceHits> hits = new SpireField<>(DanceHits::new);
    }

    @SpirePatch(clz = AbstractPlayer.class, method = "preBattlePrep")
    public static class Reset {
        public static void Prefix(AbstractPlayer player) { Counter.hits.set(player, new DanceHits()); }
    }

    // onAttack is too early (Block and other reductions) and excludes some partner procs.
    // lastDamageTaken has just been written for this hit, including overkill and THORNS.
    @SpirePatch(clz = AbstractMonster.class, method = "damage", paramtypez = {DamageInfo.class})
    public static class Damage {
        @SpireInsertPatch(locator = AfterLoss.class)
        public static void Insert(AbstractMonster enemy, DamageInfo info) {
            AbstractPlayer p = AbstractDungeon.player;
            if (p == null || AbstractDungeon.actionManager == null || AbstractDungeon.actionManager.turnHasEnded
                    || !Counter.hits.get(p).record(GameActionManager.turn, info.owner == p, enemy.lastDamageTaken)) return;
            for (AbstractCard card : p.hand.group) {
                if (card instanceof FlyingDance) card.applyPowers();
            }
        }
    }

    public static class AfterLoss extends SpireInsertLocator {
        @Override public int[] Locate(CtBehavior method) throws Exception {
            return LineFinder.findInOrder(method,
                    new Matcher.MethodCallMatcher(AbstractMonster.class, "healthBarUpdatedEvent"));
        }
    }
}
