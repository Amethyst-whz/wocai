package wocai.cards;

import com.megacrit.cardcrawl.actions.unique.DiscardPileToTopOfDeckAction;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import wocai.enums.YeLinEnums;

public class BalanceTraining extends DuelCard {
    public static final String ID = "wocai:BalanceTraining";

    public BalanceTraining() {
        super(ID, CardType.SKILL, CardRarity.COMMON, CardTarget.SELF, 1, YeLinEnums.GONG_CAI_CAI);
        baseBlock = block = 7;
    }

    @Override public void use(AbstractPlayer player, AbstractMonster target) {
        guard(player);
        addToBot(new DiscardPileToTopOfDeckAction(player));
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeBlock(3);
    }
}
