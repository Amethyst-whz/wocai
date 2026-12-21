package wocai.cards;

import com.megacrit.cardcrawl.actions.common.DrawCardAction;
import com.megacrit.cardcrawl.actions.common.GainEnergyAction;
import com.megacrit.cardcrawl.actions.common.GainGoldAction;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import wocai.enums.YeLinEnums;

public class JustATip extends CharacterCard {
    public static final String ID = "wocai:JustATip";
    private static final CardStrings TEXT = CardCrawlGame.languagePack.getCardStrings(ID);

    public JustATip() {
        super(ID, TEXT.NAME, "wocai/images/cards/skill/default.png", 0, TEXT.DESCRIPTION,
                CardType.SKILL, CardColor.RED, CardRarity.COMMON, CardTarget.SELF, YeLinEnums.AMY);
        baseMagicNumber = magicNumber = 1;
        exhaust = true;
    }

    @Override public void use(AbstractPlayer player, AbstractMonster target) {
        addToBot(new GainEnergyAction(1));
        addToBot(new DrawCardAction(player, magicNumber));
        addToBot(new GainGoldAction(5 + wocai.powers.CalmAmyPower.activateTips()));
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeMagicNumber(1);
        initializeDescription();
    }
}
