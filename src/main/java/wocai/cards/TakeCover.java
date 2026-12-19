package wocai.cards;

import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import wocai.enums.YeLinEnums;

public class TakeCover extends DuelCard {
    public static final String ID = "wocai:TakeCover";

    public TakeCover() {
        super(ID, CardType.SKILL, CardRarity.COMMON, CardTarget.SELF, 0, YeLinEnums.GONG_CAI_CAI);
        baseBlock = block = 3;
    }

    @Override protected void applyPowersToBlock() {
        int normal = baseBlock;
        if (AbstractDungeon.actionManager != null) {
            int index = played().size() - 1;
            // By use(), the current card has already entered the history.
            if (index >= 0 && played().get(index) == this) index--;
            if (index >= 0 && played().get(index).type == CardType.SKILL) baseBlock += 4;
        }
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
        upgradeBlock(2);
    }
}
