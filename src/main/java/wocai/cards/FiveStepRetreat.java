package wocai.cards;

import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import wocai.block.HuaJinBlock;

public class FiveStepRetreat extends DeflectionCard {
    public FiveStepRetreat() {
        super("wocai:FiveStepRetreat", CardType.SKILL, CardRarity.COMMON, CardTarget.SELF, 1, false);
        baseBlock = block = 5;
    }

    @Override public void use(AbstractPlayer player, AbstractMonster target) {
        HuaJinBlock.armRetreat(player);
        deflect(player, false);
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeBlock(3);
    }
}
