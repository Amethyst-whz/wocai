package wocai.relics;

import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.helpers.PowerTip;
import com.megacrit.cardcrawl.relics.AbstractRelic;
import wocai.credit.CreditAccount;
import wocai.credit.CreditSave;

public class BlackGoldCard extends BaseRelic {
    public static final String ID = "wocai:BlackGoldCard";
    private static final int CLOSED = -2;

    public BlackGoldCard() {
        super(ID, "blackGold", RelicTier.SPECIAL, LandingSound.CLINK);
    }

    @Override public void onEquip() {
        if (AbstractDungeon.actNum <= 2) CreditSave.open();
        else setCounter(CLOSED);
    }

    public static void refresh(AbstractPlayer player, CreditAccount account) {
        AbstractRelic relic = player.getRelic(ID);
        if (relic == null) return;
        int debt = account == null ? CLOSED : (int) Math.min(Integer.MAX_VALUE, account.debt());
        relic.setCounter(debt == 0 ? -1 : debt);
    }

    @Override public void setCounter(int value) {
        super.setCounter(value);
        grayscale = value == CLOSED;
        description = getUpdatedDescription();
        tips.clear();
        tips.add(new PowerTip(name, description));
        initializeTips();
    }

    @Override public String getUpdatedDescription() {
        if (counter == CLOSED) return DESCRIPTIONS[1];
        return DESCRIPTIONS[0] + (counter > 0 ? DESCRIPTIONS[2] + counter + DESCRIPTIONS[3] : "");
    }

    @Override public AbstractRelic makeCopy() {
        return new BlackGoldCard();
    }
}
