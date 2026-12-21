package wocai.cards;

import com.megacrit.cardcrawl.actions.common.GainGoldAction;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import wocai.enums.YeLinEnums;

public class AmyCommission extends CharacterCard {
    public static final String ID = "wocai:AmyCommission";
    private static final CardStrings TEXT = CardCrawlGame.languagePack.getCardStrings(ID);

    public AmyCommission() {
        super(ID, TEXT.NAME, "wocai/images/cards/skill/default.png", 0, TEXT.DESCRIPTION,
                CardType.SKILL, CardColor.RED, CardRarity.UNCOMMON, CardTarget.SELF, YeLinEnums.AMY);
        baseBlock = block = 4;
        baseMagicNumber = magicNumber = 10;
        exhaust = true;
    }

    @Override public void use(AbstractPlayer player, AbstractMonster target) {
        addToBot(new GainGoldAction(magicNumber));
        addToBot(wocai.powers.CalmAmyPower.issue(player, wocai.powers.AmyOrders.Kind.COMMISSION, block));
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeBlock(3);
        upgradeMagicNumber(5);
    }
}
