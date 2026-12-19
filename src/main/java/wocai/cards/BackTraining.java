package wocai.cards;

import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

public class BackTraining extends DuelCard {
    public static final String ID = "wocai:BackTraining";

    public BackTraining() {
        super(ID, CardType.SKILL, CardRarity.COMMON, CardTarget.SELF, 1, false);
        baseBlock = block = 8;
    }

    @Override public void use(AbstractPlayer player, AbstractMonster target) {
        guard(player);
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeBlock(3);
    }
}
