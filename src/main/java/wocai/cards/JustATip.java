package wocai.cards;

import basemod.abstracts.CustomCard;
import com.megacrit.cardcrawl.actions.common.DrawCardAction;
import com.megacrit.cardcrawl.actions.common.GainEnergyAction;
import com.megacrit.cardcrawl.ui.panels.EnergyPanel;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import wocai.enums.YeLinEnums;

public class JustATip extends CustomCard {
    public static final String ID = "wocai:JustATip";
    private static final CardStrings TEXT = CardCrawlGame.languagePack.getCardStrings(ID);

    public JustATip() {
        super(ID, TEXT.NAME, "wocai/images/cards/skill/default.png", 0, TEXT.DESCRIPTION,
                CardType.SKILL, CardColor.RED, CardRarity.COMMON, CardTarget.SELF);
        tags.add(YeLinEnums.AMY);
        baseMagicNumber = magicNumber = 1;
        exhaust = true;
    }

    @Override public void use(AbstractPlayer player, AbstractMonster target) {
        boolean empty = EnergyPanel.totalCount == 0;
        addToBot(new DrawCardAction(player, magicNumber));
        if (empty) addToBot(new GainEnergyAction(1));
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeMagicNumber(1);
        initializeDescription();
    }
}
