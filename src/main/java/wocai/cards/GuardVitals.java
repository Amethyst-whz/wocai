package wocai.cards;

import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import wocai.powers.AttackHistory;

public class GuardVitals extends DuelCard {
    public static final String ID = "wocai:GuardVitals";

    public GuardVitals() {
        super(ID, CardType.SKILL, CardRarity.COMMON, CardTarget.SELF, 1, false);
        baseBlock = block = 5;
    }

    @Override protected void applyPowersToBlock() {
        int normal = baseBlock;
        baseBlock += 2 * AttackHistory.count();
        try {
            super.applyPowersToBlock();
        } finally {
            baseBlock = normal;
        }
        isBlockModified = block != normal;
    }

    @Override public void use(AbstractPlayer player, AbstractMonster target) {
        applyPowersToBlock();
        guard(player);
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeBlock(3);
    }
}
