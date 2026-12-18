package wocai.events;

import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.events.AbstractImageEvent;
import com.megacrit.cardcrawl.localization.EventStrings;
import wocai.credit.CreditSave;
import wocai.relics.BlackGoldCard;

public class ActivityFund extends AbstractImageEvent {
    public static final String ID = "wocai:ActivityFund";
    private static final EventStrings TEXT = CardCrawlGame.languagePack.getEventString(ID);
    private boolean finished;

    public static boolean available() {
        return AbstractDungeon.actNum == 1 && CreditSave.current() == null
                && !AbstractDungeon.player.hasRelic(BlackGoldCard.ID);
    }

    public ActivityFund() {
        super(TEXT.NAME, TEXT.DESCRIPTIONS[0], "wocai/images/events/fund.png");
        imageEventText.setDialogOption(TEXT.OPTIONS[0], new BlackGoldCard());
        imageEventText.setDialogOption(TEXT.OPTIONS[1]);
    }

    @Override protected void buttonEffect(int choice) {
        if (finished) {
            openMap();
            return;
        }
        finished = true;
        if (choice == 0 && available()) {
            BlackGoldCard card = new BlackGoldCard();
            AbstractDungeon.getCurrRoom().spawnRelicAndObtain(Settings.WIDTH / 2f, Settings.HEIGHT / 2f, card);
            logMetricObtainRelic(ID, "Accept", card);
            showProceedScreen(TEXT.DESCRIPTIONS[1]);
        } else {
            logMetricIgnored(ID);
            showProceedScreen(TEXT.DESCRIPTIONS[2]);
        }
    }
}
