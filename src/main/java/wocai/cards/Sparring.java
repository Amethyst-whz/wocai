package wocai.cards;

import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import wocai.block.HuaJinBlock;
import wocai.powers.SparringPower;

public class Sparring extends DuelCard {
    public static final String ID = "wocai:Sparring";

    public Sparring() {
        super(ID, CardType.SKILL, CardRarity.COMMON, CardTarget.SELF, 0, true);
        baseBlock = block = 2;
    }

    @Override public void use(AbstractPlayer player, AbstractMonster target) {
        addToBot(new HuaJinBlock(player, block, false));
        addToBot(new ApplyPowerAction(player, player, new SparringPower(player, upgraded), 4));
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeBlock(1);
        rawDescription = CardCrawlGame.languagePack.getCardStrings(ID).UPGRADE_DESCRIPTION;
        initializeDescription();
    }
}
