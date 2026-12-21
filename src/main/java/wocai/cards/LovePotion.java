package wocai.cards;

import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import wocai.enums.YeLinEnums;
import wocai.powers.ChangeIntentPower;

public class LovePotion extends CharacterCard {
    public static final String ID = "wocai:LovePotion";
    private static final CardStrings TEXT = CardCrawlGame.languagePack.getCardStrings(ID);

    public LovePotion() {
        super(ID, TEXT.NAME, "wocai/images/cards/skill/default.png", 1, TEXT.DESCRIPTION,
                CardType.SKILL, CardColor.COLORLESS, CardRarity.SPECIAL, CardTarget.ENEMY, YeLinEnums.ZHUANG_NI);
        exhaust = true;
    }

    @Override public void use(AbstractPlayer player, AbstractMonster enemy) {
        if (enemy != null && enemy.intent.name().startsWith("ATTACK"))
            addToBot(new ApplyPowerAction(enemy, player, new ChangeIntentPower(enemy), 1));
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeBaseCost(0);
    }
}
