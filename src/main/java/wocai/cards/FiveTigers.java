package wocai.cards;

import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.DexterityPower;
import com.megacrit.cardcrawl.powers.StrengthPower;

public class FiveTigers extends DuelCard {
    public static final String ID = "wocai:FiveTigers";

    public FiveTigers() {
        super(ID, CardType.SKILL, CardRarity.RARE, CardTarget.ALL_ENEMY, 1, false);
        exhaust = true;
    }

    @Override public void use(AbstractPlayer player, AbstractMonster target) {
        addToBot(new ApplyPowerAction(player, player, new StrengthPower(player, 1), 1));
        addToBot(new ApplyPowerAction(player, player, new DexterityPower(player, 1), 1));
        weakenAndExposeAll(player, 1, 1);
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        exhaust = false;
        rawDescription = CardCrawlGame.languagePack.getCardStrings(ID).UPGRADE_DESCRIPTION;
        initializeDescription();
    }
}
