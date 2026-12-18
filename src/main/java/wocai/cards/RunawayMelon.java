package wocai.cards;

import basemod.abstracts.CustomCard;
import com.megacrit.cardcrawl.actions.AbstractGameAction.AttackEffect;
import com.megacrit.cardcrawl.actions.common.DamageAction;
import com.megacrit.cardcrawl.actions.common.ExhaustAction;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import wocai.enums.YeLinEnums;

public class RunawayMelon extends CustomCard {
    public static final String ID = "wocai:RunawayMelon";
    private static final CardStrings TEXT = CardCrawlGame.languagePack.getCardStrings(ID);

    public RunawayMelon() {
        super(ID, TEXT.NAME, "wocai/images/cards/attack/default.png", 1, TEXT.DESCRIPTION,
                CardType.ATTACK, CardColor.RED, CardRarity.COMMON, CardTarget.ENEMY);
        tags.add(YeLinEnums.ZHUANG_NI);
        baseDamage = damage = 14;
    }

    @Override public void use(AbstractPlayer player, AbstractMonster target) {
        addToBot(new ExhaustAction(1, false));
        // Resolve the blockable mishap before the hit, even if the hit ends combat.
        if (AbstractDungeon.cardRandomRng.randomBoolean()) {
            addToBot(new DamageAction(player, new DamageInfo(player, 1, DamageInfo.DamageType.THORNS),
                    AttackEffect.BLUNT_LIGHT));
        }
        addToBot(new DamageAction(target, new DamageInfo(player, damage, damageTypeForTurn),
                AttackEffect.BLUNT_HEAVY));
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeDamage(4);
    }
}
