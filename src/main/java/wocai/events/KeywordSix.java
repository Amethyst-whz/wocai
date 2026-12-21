package wocai.events;

import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.events.AbstractImageEvent;
import com.megacrit.cardcrawl.localization.EventStrings;
import com.megacrit.cardcrawl.vfx.cardManip.ShowCardAndObtainEffect;
import wocai.cards.PoliceRevolver;

public class KeywordSix extends AbstractImageEvent {
    public static final String ID = "wocai:KeywordSix";
    private static final EventStrings TEXT = CardCrawlGame.languagePack.getEventString(ID);
    private static final int HEAL = 12;
    private boolean finished;
    private ShowCardAndObtainEffect reward;

    public KeywordSix() {
        super(TEXT.NAME, TEXT.DESCRIPTIONS[0], "wocai/images/badge.png");
        imageEventText.setDialogOption(TEXT.OPTIONS[0], new PoliceRevolver());
        imageEventText.setDialogOption(TEXT.OPTIONS[1] + HEAL + TEXT.OPTIONS[2]);
    }

    @Override protected void buttonEffect(int choice) {
        if (finished) return;
        finished = true;
        if (choice == 0) {
            PoliceRevolver card = new PoliceRevolver();
            reward = new ShowCardAndObtainEffect(card, Settings.WIDTH / 2f, Settings.HEIGHT / 2f);
            AbstractDungeon.effectList.add(reward);
            logMetricObtainCard(ID, "Safekeeping", card);
        } else {
            int before = AbstractDungeon.player.currentHealth;
            AbstractDungeon.player.heal(HEAL);
            logMetricHeal(ID, "Dinner", AbstractDungeon.player.currentHealth - before);
            openMap();
        }
    }

    @Override public void update() {
        super.update();
        // Let the card reach the deck before opening the map, without a second dialog.
        if (reward != null && reward.isDone) {
            reward = null;
            openMap();
        }
    }
}
