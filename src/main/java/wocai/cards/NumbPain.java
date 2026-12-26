package wocai.cards;

import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import wocai.powers.BerserkerModePower;
import wocai.powers.BerserkerRules;
import wocai.powers.DelayedPainPower;

public class NumbPain extends DuelCard {
    public static final String ID = "wocai:NumbPain";

    public NumbPain() {
        super(ID, CardType.SKILL, CardRarity.UNCOMMON, CardTarget.SELF, 0, false);
        baseBlock = block = 4;
        baseMagicNumber = magicNumber = 10;
    }

    // While active, show the actual modified Block once, including Dexterity and Frail.
    @Override public void applyPowers() {
        super.applyPowers();
        CardStrings text = CardCrawlGame.languagePack.getCardStrings(ID);
        String next = BerserkerModePower.active(AbstractDungeon.player)
                ? text.EXTENDED_DESCRIPTION[0] : text.DESCRIPTION;
        if (!next.equals(rawDescription)) {
            rawDescription = next;
            initializeDescription();
        }
    }

    @Override protected void applyPowersToBlock() {
        int original = baseBlock;
        if (BerserkerModePower.active(AbstractDungeon.player)) baseBlock = magicNumber;
        try {
            super.applyPowersToBlock();
        } finally {
            baseBlock = original;
        }
        isBlockModified = block != original;
    }

    @Override public void use(AbstractPlayer player, AbstractMonster target) {
        applyPowersToBlock();
        guard(player);
        if (!BerserkerModePower.active(player) || BerserkerRules.belowHalf(player.currentHealth, player.maxHealth)) return;
        addToBot(new ApplyPowerAction(player, player, new DelayedPainPower(player, 3), 3));
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeBlock(2);
        upgradeMagicNumber(4);
    }
}
