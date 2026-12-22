package wocai.relics;

import com.megacrit.cardcrawl.relics.AbstractRelic;
import wocai.enums.YeLinEnums;

public class HeartStone extends PartnerKeepsake {
    public static final String ID = "wocai:HeartStone";

    public HeartStone() { super(ID, YeLinEnums.XIAO_QIN); }
    @Override public AbstractRelic makeCopy() { return new HeartStone(); }
}
