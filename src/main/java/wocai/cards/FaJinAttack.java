package wocai.cards;

import com.megacrit.cardcrawl.actions.AbstractGameAction.AttackEffect;
import com.megacrit.cardcrawl.actions.common.DamageAllEnemiesAction;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import wocai.block.HuaJinCounter;
import wocai.enums.YeLinEnums;
import wocai.powers.BerserkerModePower;
import wocai.powers.BerserkerRules;
import wocai.powers.FaJinCountPower;

public abstract class FaJinAttack extends ConditionalStrike {
    public final int jinCost;

    protected FaJinAttack(String id, CardRarity rarity, boolean area, int cost, int base, int points) {
        super(id, CardType.ATTACK, rarity, area ? CardTarget.ALL_ENEMY : CardTarget.ENEMY, cost, false);
        tags.add(YeLinEnums.FA_JIN);
        isMultiDamage = area;
        baseDamage = damage = base;
        jinCost = points;
    }

    private boolean allowed(AbstractPlayer player) {
        return BerserkerRules.canRelease(BerserkerModePower.level(player), hasTag(YeLinEnums.SPECIAL_FA_JIN));
    }

    @Override public boolean canUse(AbstractPlayer player, AbstractMonster target) {
        if (!allowed(player)) {
            cantUseMessage = CardCrawlGame.languagePack.getCardStrings(cardID).EXTENDED_DESCRIPTION[0];
            return false;
        }
        return super.canUse(player, target);
    }

    @Override protected int extraDamage(AbstractMonster target) {
        AbstractPlayer player = AbstractDungeon.player;
        return allowed(player) && HuaJinCounter.payment(FaJinCountPower.balance(player), jinCost) > 0 ? 6 : 0;
    }

    @Override public void use(AbstractPlayer player, AbstractMonster target) {
        if (!allowed(player)) return;
        calculateCardDamage(target);
        FaJinCountPower.spend(player, jinCost);
        if (isMultiDamage)
            addToBot(new DamageAllEnemiesAction(player, multiDamage, damageTypeForTurn, AttackEffect.SLASH_HORIZONTAL));
        else hit(player, target, damage);
    }
}
