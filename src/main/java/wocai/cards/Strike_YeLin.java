package wocai.cards;

import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.DamageAction;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import wocai.enums.YeLinEnums;

public class Strike_YeLin extends CharacterCard {
    public static final String ID = "wocai:Strike_YeLin";
    private static final CardStrings TEXT = CardCrawlGame.languagePack.getCardStrings(ID);

    public Strike_YeLin() {
        super(ID, TEXT.NAME, "wocai/images/badge.png", 1, TEXT.DESCRIPTION,
                CardType.ATTACK, CardColor.RED, CardRarity.BASIC, CardTarget.ENEMY, YeLinEnums.YE_LIN);
        baseDamage = damage = 6;
        tags.add(CardTags.STRIKE);
        tags.add(CardTags.STARTER_STRIKE);
    }

    @Override public void use(AbstractPlayer player, AbstractMonster target) {
        addToBot(new DamageAction(target, new DamageInfo(player, damage, damageTypeForTurn),
                AbstractGameAction.AttackEffect.SLASH_DIAGONAL));
    }

    @Override public void upgrade() {
        if (!upgraded) {
            upgradeName();
            upgradeDamage(3);
        }
    }
}
