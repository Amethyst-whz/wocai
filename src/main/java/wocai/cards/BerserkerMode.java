package wocai.cards;

import basemod.abstracts.CustomCard;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import wocai.powers.BerserkerModePower;

public class BerserkerMode extends CustomCard {
    public static final String ID = "wocai:BerserkerMode";
    private static final CardStrings TEXT = CardCrawlGame.languagePack.getCardStrings(ID);

    public BerserkerMode() {
        super(ID, TEXT.NAME, "wocai/images/cards/skill/default.png", 1, TEXT.DESCRIPTION,
                CardType.SKILL, CardColor.RED, CardRarity.SPECIAL, CardTarget.SELF);
        selfRetain = true;
        exhaust = true;
    }

    static ApplyPowerAction gain(AbstractPlayer player) {
        return new ApplyPowerAction(player, player, new BerserkerModePower(player), 1);
    }

    @Override public void use(AbstractPlayer player, AbstractMonster target) {
        addToBot(gain(player));
    }

    @Override public void upgrade() {
        if (!upgraded) {
            upgradeName();
            upgradeBaseCost(0);
        }
    }
}
