package wocai.cards;

import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import wocai.powers.BerserkerModePower;

public class GuardVitals extends DuelCard {
    public static final String ID = "wocai:GuardVitals";

    public GuardVitals() {
        super(ID, CardType.SKILL, CardRarity.COMMON, CardTarget.SELF, 1, false);
        baseBlock = block = 7;
    }

    @Override protected void applyPowersToBlock() {
        int normal = baseBlock;
        if (AbstractDungeon.actionManager != null && BerserkerModePower.level(AbstractDungeon.player) >= 2) {
            for (AbstractCard card : played()) if (card.type == CardType.ATTACK) baseBlock += 3;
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
        upgradeBlock(3);
    }
}
