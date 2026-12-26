package wocai.cards;

import com.megacrit.cardcrawl.actions.AbstractGameAction.AttackEffect;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.DamageAction;
import com.megacrit.cardcrawl.actions.common.GainBlockAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.VulnerablePower;
import com.megacrit.cardcrawl.powers.WeakPower;
import wocai.enums.YeLinEnums;

import java.util.List;
import java.util.Locale;

/** Shared presentation and turn history for Ye Lin and partners. */
public abstract class DuelCard extends CharacterCard {
    protected DuelCard(String id, CardType type, CardRarity rarity, CardTarget target, int cost, boolean xiaoqin) {
        this(id, type, rarity, target, cost, xiaoqin ? YeLinEnums.XIAO_QIN : YeLinEnums.YE_LIN);
    }

    protected DuelCard(String id, CardType type, CardRarity rarity, CardTarget target, int cost, CardTags character) {
        super(id, CardCrawlGame.languagePack.getCardStrings(id).NAME,
                "wocai/images/cards/" + type.name().toLowerCase(Locale.ROOT) + "/default.png",
                cost, CardCrawlGame.languagePack.getCardStrings(id).DESCRIPTION, type, CardColor.RED, rarity, target, character);
    }

    protected int secondaryDamage(AbstractMonster enemy, int base) {
        int savedBase = baseDamage, savedDamage = damage;
        boolean modified = isDamageModified;
        try {
            baseDamage = base;
            calculateCardDamage(enemy);
            return damage;
        } finally {
            baseDamage = savedBase;
            damage = savedDamage;
            isDamageModified = modified;
        }
    }

    protected void hit(AbstractPlayer player, AbstractMonster enemy, int value) {
        addToBot(new DamageAction(enemy, new DamageInfo(player, value, damageTypeForTurn), AttackEffect.BLUNT_HEAVY));
    }

    /** Weak resolves first, so one Artifact blocks only Weak. */
    public static void weakenAndExposeAll(AbstractPlayer player, int weak, int vulnerable) {
        for (AbstractMonster enemy : AbstractDungeon.getMonsters().monsters) {
            if (enemy.isDeadOrEscaped() || enemy.halfDead) continue;
            if (weak > 0) AbstractDungeon.actionManager.addToBottom(
                    new ApplyPowerAction(enemy, player, new WeakPower(enemy, weak, false), weak));
            if (vulnerable > 0) AbstractDungeon.actionManager.addToBottom(
                    new ApplyPowerAction(enemy, player, new VulnerablePower(enemy, vulnerable, false), vulnerable));
        }
    }

    protected void guard(AbstractPlayer player) {
        addToBot(new GainBlockAction(player, player, block));
    }

    protected static List<AbstractCard> played() {
        return AbstractDungeon.actionManager.cardsPlayedThisTurn;
    }

    public static boolean isYeLin(AbstractCard card) {
        return card.hasTag(YeLinEnums.YE_LIN);
    }

    public static boolean isXiaoqin(AbstractCard card) {
        return card.hasTag(YeLinEnums.XIAO_QIN) && !(card instanceof LifelongRival);
    }
}
