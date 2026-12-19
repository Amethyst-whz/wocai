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
    public final int jinLimit;
    private final int maxBonus;

    protected FaJinAttack(String id, CardRarity rarity, boolean area, int cost, int base, int points, int maxBonus) {
        super(id, CardType.ATTACK, rarity, area ? CardTarget.ALL_ENEMY : CardTarget.ENEMY, cost, false);
        tags.add(YeLinEnums.FA_JIN);
        isMultiDamage = area;
        baseDamage = damage = base;
        jinLimit = points;
        this.maxBonus = maxBonus;
    }

    private boolean canRelease(AbstractPlayer player) {
        return BerserkerRules.canRelease(BerserkerModePower.level(player));
    }

    @Override protected int extraDamage(AbstractMonster target) {
        AbstractPlayer player = AbstractDungeon.player;
        return canRelease(player) ? HuaJinCounter.releaseBonus(FaJinCountPower.balance(player), jinLimit, maxBonus) : 0;
    }

    @Override public void use(AbstractPlayer player, AbstractMonster target) {
        calculateCardDamage(target);
        if (canRelease(player)) FaJinCountPower.spend(player, jinLimit);
        deal(player, target);
    }

    protected void deal(AbstractPlayer player, AbstractMonster target) {
        if (isMultiDamage)
            addToBot(new DamageAllEnemiesAction(player, multiDamage, damageTypeForTurn, AttackEffect.SLASH_HORIZONTAL));
        else hit(player, target, damage);
    }
}
