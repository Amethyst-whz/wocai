package wocai.cards;

import com.megacrit.cardcrawl.actions.AbstractGameAction.AttackEffect;
import com.megacrit.cardcrawl.actions.common.DamageAllEnemiesAction;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import wocai.block.HuaJinCounter;
import wocai.enums.YeLinEnums;
import wocai.powers.BerserkerModePower;
import wocai.powers.BerserkerRules;
import wocai.powers.FaJinCountPower;

public abstract class FaJinAttack extends ConditionalStrike {
    // A negative magic number is the normal unused value on cards without a numeric cap.
    protected static final int ALL = -1;

    final int jinLimit() {
        return magicNumber == ALL ? Integer.MAX_VALUE : magicNumber;
    }

    final String jinBadge() {
        return magicNumber == ALL ? "X" : Integer.toString(magicNumber);
    }

    protected boolean spentOnLastUse;

    protected FaJinAttack(String id, CardRarity rarity, boolean area, int cost, int base, int points) {
        this(id, rarity, area, cost, base, points, false);
    }

    protected FaJinAttack(String id, CardRarity rarity, boolean area, int cost, int base, int points, boolean xiaoqin) {
        super(id, CardType.ATTACK, rarity, area ? CardTarget.ALL_ENEMY : CardTarget.ENEMY, cost, xiaoqin);
        tags.add(YeLinEnums.FA_JIN);
        isMultiDamage = area;
        baseDamage = damage = base;
        baseMagicNumber = magicNumber = points;
    }

    protected boolean canRelease(AbstractPlayer player) {
        return BerserkerRules.canRelease(BerserkerModePower.level(player));
    }

    @Override protected int extraDamage(AbstractMonster target) {
        AbstractPlayer player = AbstractDungeon.player;
        return canRelease(player) ? HuaJinCounter.payment(FaJinCountPower.balance(player), jinLimit()) : 0;
    }

    @Override public void use(AbstractPlayer player, AbstractMonster target) {
        calculateCardDamage(target);
        int paid = canRelease(player) ? FaJinCountPower.spend(player, jinLimit()) : 0;
        spentOnLastUse = paid > 0;
        beforeRelease(player, paid);
        deal(player, target);
        if (paid > 0) afterRelease(player, paid);
    }

    static boolean lastCardSpentJin() {
        if (AbstractDungeon.actionManager == null || played().isEmpty()) return false;
        Object last = played().get(played().size() - 1);
        return last instanceof FaJinAttack && ((FaJinAttack) last).spentOnLastUse;
    }

    protected void beforeRelease(AbstractPlayer player, int paid) {}

    /** Once per card, after queuing all hits. Only this payment counts. */
    protected void afterRelease(AbstractPlayer player, int paid) {}

    protected void deal(AbstractPlayer player, AbstractMonster target) {
        if (isMultiDamage)
            addToBot(new DamageAllEnemiesAction(player, multiDamage, damageTypeForTurn, AttackEffect.SLASH_HORIZONTAL));
        else hit(player, target, damage);
    }
}
