package wocai.cards;

import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import wocai.enums.YeLinEnums;
import wocai.powers.StockUpPower;

public class StockUp extends DuelCard {
    public StockUp() {
        super("wocai:StockUp", CardType.SKILL, CardRarity.RARE, CardTarget.SELF, 2, YeLinEnums.SHU_SHA);
        baseBlock = block = 14;
        baseMagicNumber = magicNumber = 4;
        exhaust = true;
        tags.add(CardTags.HEALING);
    }

    @Override public void use(AbstractPlayer player, AbstractMonster target) {
        guard(player);
        addToBot(new ApplyPowerAction(player, player, new StockUpPower(player, magicNumber), magicNumber));
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeBlock(4);
        upgradeMagicNumber(2);
    }
}
