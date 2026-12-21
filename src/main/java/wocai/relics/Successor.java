package wocai.relics;

import com.megacrit.cardcrawl.relics.AbstractRelic;

public class Successor extends BaseRelic {
    public static final String ID = "wocai:Successor";

    public Successor() { super(ID, "example", RelicTier.SPECIAL, LandingSound.MAGICAL); }
    @Override public AbstractRelic makeCopy() { return new Successor(); }
    @Override public String getUpdatedDescription() { return DESCRIPTIONS[0]; }
}
