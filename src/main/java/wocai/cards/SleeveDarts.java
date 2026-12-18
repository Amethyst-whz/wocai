package wocai.cards;

import basemod.abstracts.CustomCard;
import com.megacrit.cardcrawl.actions.AbstractGameAction.AttackEffect;
import com.megacrit.cardcrawl.actions.common.DamageAllEnemiesAction;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

public class SleeveDarts extends CustomCard {
    public static final String ID = "wocai:SleeveDarts";
    private static final CardStrings TEXT = CardCrawlGame.languagePack.getCardStrings(ID);

    public SleeveDarts() {
        super(ID, TEXT.NAME, "wocai/images/cards/attack/default.png", 1, TEXT.DESCRIPTION,
                CardType.ATTACK, CardColor.RED, CardRarity.COMMON, CardTarget.ALL_ENEMY);
        tags.add(wocai.enums.YeLinEnums.SHU_SHA);
        baseDamage = damage = 8;
        isMultiDamage = true;
    }

    @Override public void use(AbstractPlayer player, AbstractMonster target) {
        addToBot(new DamageAllEnemiesAction(player, multiDamage, damageTypeForTurn, AttackEffect.SLASH_HORIZONTAL));
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeDamage(3);
    }
}
