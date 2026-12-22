package wocai.relics;

import com.megacrit.cardcrawl.relics.AbstractRelic;
import wocai.enums.YeLinEnums;

public class OldPhotographs extends PartnerKeepsake {
    public static final String ID = "wocai:OldPhotographs";

    public OldPhotographs() { super(ID, YeLinEnums.SHU_SHA); }
    @Override public AbstractRelic makeCopy() { return new OldPhotographs(); }
}
