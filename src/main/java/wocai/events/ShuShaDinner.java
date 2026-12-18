package wocai.events;

import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.events.AbstractImageEvent;
import com.megacrit.cardcrawl.localization.EventStrings;
import com.megacrit.cardcrawl.vfx.cardManip.ShowCardAndObtainEffect;
import wocai.cards.BeefStew;

public class ShuShaDinner extends AbstractImageEvent {
    public static final String ID = "wocai:ShuShaDinner";
    private static final EventStrings TEXT = CardCrawlGame.languagePack.getEventString(ID);
    private boolean finished;

    public ShuShaDinner() {
        super(TEXT.NAME, TEXT.DESCRIPTIONS[0], "wocai/images/badge.png");
        imageEventText.setDialogOption(TEXT.OPTIONS[0], new BeefStew());
        imageEventText.setDialogOption(TEXT.OPTIONS[1]);
    }

    @Override protected void buttonEffect(int choice) {
        if (finished) {
            openMap();
            return;
        }
        finished = true;
        if (choice == 0) {
            BeefStew card = new BeefStew();
            AbstractDungeon.effectList.add(new ShowCardAndObtainEffect(card, Settings.WIDTH / 2f, Settings.HEIGHT / 2f));
            logMetricObtainCard(ID, "Dinner", card);
            showProceedScreen(TEXT.DESCRIPTIONS[1]);
        } else {
            logMetricIgnored(ID);
            openMap();
        }
    }
}
