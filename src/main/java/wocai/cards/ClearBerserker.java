package wocai.cards;

import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.localization.CardStrings;
import wocai.powers.BerserkerRules;

public class ClearBerserker extends BerserkerMode {
    public static final String ID = "wocai:ClearBerserker";
    private static final CardStrings TEXT = CardCrawlGame.languagePack.getCardStrings(ID);

    public ClearBerserker() { super(ID, TEXT, 0); }

    @Override protected BerserkerRules.Mode mode() { return BerserkerRules.Mode.CLEAR; }

    @Override public boolean canUpgrade() { return false; }
    @Override public void upgrade() {}
}
