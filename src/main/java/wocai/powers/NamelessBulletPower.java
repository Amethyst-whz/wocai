package wocai.powers;

import com.evacipated.cardcrawl.modthespire.lib.*;
import com.megacrit.cardcrawl.actions.AbstractGameAction.AttackEffect;
import com.megacrit.cardcrawl.actions.common.DamageAction;
import com.megacrit.cardcrawl.actions.common.RemoveSpecificPowerAction;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.AbstractPower;
import javassist.CtBehavior;
import wocai.cards.NamelessBullet;

public class NamelessBulletPower extends AbstractPower {
    private final BulletCharges charges = new BulletCharges();

    public NamelessBulletPower(AbstractPlayer player, int damage) {
        owner = player;
        ID = NamelessBullet.ID;
        name = CardCrawlGame.languagePack.getPowerStrings(ID).NAME;
        type = PowerType.BUFF;
        loadRegion("buffer");
        stackPower(damage);
    }

    @Override public void stackPower(int damage) {
        charges.add(damage);
        amount = charges.size();
        updateDescription();
    }

    @Override public void updateDescription() {
        String[] text = CardCrawlGame.languagePack.getPowerStrings(ID).DESCRIPTIONS;
        description = text[0] + charges.next() + text[1] + amount + text[2];
    }

    private void intercept(DamageInfo info, int[] incoming) {
        int damage = charges.fire(owner.currentHealth, incoming[0]);
        if (damage == 0) return;
        incoming[0] = 0;
        amount = charges.size();
        flash();
        AbstractMonster target = info.owner instanceof AbstractMonster && !info.owner.isDeadOrEscaped()
                ? (AbstractMonster) info.owner : AbstractDungeon.getRandomMonster();
        if (target != null) {
            addToTop(new DamageAction(target, new DamageInfo(owner, damage, DamageInfo.DamageType.THORNS),
                    AttackEffect.BLUNT_HEAVY));
        }
        if (amount == 0) addToTop(new RemoveSpecificPowerAction(owner, owner, this));
        else updateDescription();
    }

    // After block, Buffer and last-chance relic reductions, before HP-loss callbacks.
    @SpirePatch(clz = AbstractPlayer.class, method = "damage", paramtypez = {DamageInfo.class})
    public static class LethalHit {
        @SpireInsertPatch(locator = BeforeDamageRecord.class, localvars = {"damageAmount"})
        public static void Insert(AbstractPlayer player, DamageInfo info, @ByRef int[] damageAmount) {
            AbstractPower power = player.getPower(NamelessBullet.ID);
            if (power instanceof NamelessBulletPower) {
                ((NamelessBulletPower) power).intercept(info, damageAmount);
            }
        }
    }

    public static class BeforeDamageRecord extends SpireInsertLocator {
        @Override public int[] Locate(CtBehavior method) throws Exception {
            return LineFinder.findInOrder(method,
                    new Matcher.FieldAccessMatcher(AbstractPlayer.class, "lastDamageTaken"));
        }
    }
}
