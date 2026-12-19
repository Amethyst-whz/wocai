package wocai.cards;

import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import wocai.powers.BerserkerModePower;
import wocai.powers.DelayedPainPower;

public class NumbPain extends DuelCard {
    public static final String ID = "wocai:NumbPain";

    public NumbPain() {
        super(ID, CardType.SKILL, CardRarity.UNCOMMON, CardTarget.SELF, 0, false);
        baseBlock = block = 11;
    }

    @Override public boolean canUse(AbstractPlayer player, AbstractMonster target) {
        if (BerserkerModePower.level(player) == 0) {
            cantUseMessage = CardCrawlGame.languagePack.getCardStrings(ID).EXTENDED_DESCRIPTION[0];
            return false;
        }
        return super.canUse(player, target);
    }

    @Override public void use(AbstractPlayer player, AbstractMonster target) {
        if (BerserkerModePower.level(player) == 0) return;
        guard(player);
        addToBot(new ApplyPowerAction(player, player, new DelayedPainPower(player, 3), 3));
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeBlock(4);
    }
}
