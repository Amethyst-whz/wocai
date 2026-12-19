package wocai.cards;

import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import wocai.powers.LifelongRivalPower;

public class LifelongRival extends DuelCard {
    public static final String ID = "wocai:LifelongRival";

    public LifelongRival() {
        super(ID, CardType.POWER, CardRarity.RARE, CardTarget.SELF, 1, true);
    }

    @Override public void use(AbstractPlayer player, AbstractMonster target) {
        if (!player.hasPower(LifelongRivalPower.POWER_ID))
            addToBot(new ApplyPowerAction(player, player, new LifelongRivalPower(player)));
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        isInnate = true;
        rawDescription = CardCrawlGame.languagePack.getCardStrings(ID).UPGRADE_DESCRIPTION;
        initializeDescription();
    }
}
