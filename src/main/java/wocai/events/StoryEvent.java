package wocai.events;

import basemod.BaseMod;
import basemod.eventUtil.AddEventParams;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.*;
import com.megacrit.cardcrawl.events.AbstractImageEvent;
import com.megacrit.cardcrawl.helpers.MonsterHelper;
import com.megacrit.cardcrawl.localization.EventStrings;
import com.megacrit.cardcrawl.relics.AbstractRelic;
import com.megacrit.cardcrawl.rooms.AbstractRoom;
import com.megacrit.cardcrawl.vfx.cardManip.ShowCardAndObtainEffect;
import wocai.credit.PaymentPatches;
import wocai.cards.DontYouDie;
import wocai.cards.LovePotion;
import wocai.enums.YeLinEnums;
import wocai.relics.*;

/** A single choice followed by a result page. No random card or relic pool changes. */
public abstract class StoryEvent extends AbstractImageEvent {
    private final String id;
    final EventStrings text;
    final AbstractPlayer player = AbstractDungeon.player;
    private boolean finished;

    public static void register() {
        BaseMod.addSaveField("wocai:ToyTaken", new ToyChoice());
        BaseMod.addEvent(event(Toy.ID, Toy.class, Exordium.ID)
                .spawnCondition(ToyChoice::available).create());
        BaseMod.addEvent(event(Ring.ID, Ring.class, TheCity.ID)
                .spawnCondition(() -> ToyChoice.available() && missing(PlasticRing.ID)).create());
        BaseMod.addEvent(event(Rabbit.ID, Rabbit.class, Exordium.ID)
                .spawnCondition(() -> missing(LittleRabbit.ID)).create());
        BaseMod.addEvent(event(Tree.ID, Tree.class, Exordium.ID)
                .spawnCondition(() -> AbstractDungeon.player.maxHealth > 3).create());
        BaseMod.addEvent(event(Inheritance.ID, Inheritance.class, TheCity.ID)
                .spawnCondition(() -> missing(Successor.ID)).create());
        BaseMod.addEvent(event(Blizzard.ID, Blizzard.class, TheCity.ID)
                .spawnCondition(() -> missing(VirtualMonitor.ID)).create());
        BaseMod.addEvent(event(TrueName.ID, TrueName.class, TheCity.ID)
                .spawnCondition(() -> missing(XiaoyinWatch.ID)).create());
        BaseMod.addEvent(event(Potion.ID, Potion.class, TheBeyond.ID).create());
    }

    private static boolean missing(String id) {
        return AbstractDungeon.player != null && !AbstractDungeon.player.hasRelic(id);
    }

    private static AddEventParams.Builder event(String id, Class<? extends StoryEvent> type, String act) {
        return new AddEventParams.Builder(id, type).playerClass(YeLinEnums.YELIN).dungeonID(act);
    }

    private StoryEvent(String id) {
        this(id, CardCrawlGame.languagePack.getEventString(id));
    }

    private StoryEvent(String id, EventStrings text) {
        super(text.NAME, text.DESCRIPTIONS[0], "wocai/images/badge.png");
        this.id = id;
        this.text = text;
    }

    boolean affordable(int price) { return player.gold >= price || PaymentPatches.canBorrow(player); }

    void offer(AbstractRelic relic) {
        imageEventText.setDialogOption(text.OPTIONS[0], relic);
        imageEventText.setDialogOption(text.OPTIONS[1]);
    }

    @Override protected final void buttonEffect(int choice) {
        if (finished) { openMap(); return; }
        finished = true;
        resolve(choice);
    }

    abstract void resolve(int choice);

    void leave() {
        logMetricIgnored(id);
        openMap();
    }

    void obtain(AbstractRelic relic, int cost) {
        if (cost > 0) PaymentPatches.pay(player, cost);
        AbstractDungeon.getCurrRoom().spawnRelicAndObtain(Settings.WIDTH / 2f, Settings.HEIGHT / 2f, relic);
        if (cost > 0) logMetricObtainRelicAtCost(id, "Buy", relic, cost);
        else logMetricObtainRelic(id, "Take", relic);
        showProceedScreen(text.DESCRIPTIONS[1]);
    }

    void receive(AbstractCard card) {
        AbstractDungeon.effectList.add(new ShowCardAndObtainEffect(card, Settings.WIDTH / 2f, Settings.HEIGHT / 2f));
        logMetricObtainCard(id, "Take", card);
        showProceedScreen(text.DESCRIPTIONS[1]);
    }

    public static class Toy extends StoryEvent {
        public static final String ID = "wocai:TakeToy";
        public Toy() { super(ID); offer(new YeLin_Relic()); }
        @Override void resolve(int choice) {
            if (choice != 0 || !ToyChoice.available()) { leave(); return; }
            ToyChoice.take();
            obtain(new YeLin_Relic(), 0);
        }
    }

    public static class Ring extends StoryEvent {
        public static final String ID = "wocai:StreetRing";
        public Ring() {
            super(ID);
            if (affordable(2) && ToyChoice.available()) imageEventText.setDialogOption(text.OPTIONS[0], new PlasticRing());
            else imageEventText.setDialogOption(text.OPTIONS[2], true);
            imageEventText.setDialogOption(text.OPTIONS[1]);
        }
        @Override void resolve(int choice) {
            if (choice == 0 && affordable(2) && ToyChoice.available()) obtain(new PlasticRing(), 2);
            else leave();
        }
    }

    public static class Rabbit extends StoryEvent {
        public static final String ID = "wocai:RabbitBridge";
        public Rabbit() {
            super(ID);
            if (affordable(50)) imageEventText.setDialogOption(text.OPTIONS[0], new LittleRabbit());
            else imageEventText.setDialogOption(text.OPTIONS[3], true);
            imageEventText.setDialogOption(text.OPTIONS[1], new LittleRabbit());
            imageEventText.setDialogOption(text.OPTIONS[2]);
        }
        @Override void resolve(int choice) {
            if (choice == 0 && affordable(50)) obtain(new LittleRabbit(), 50);
            else if (choice == 1) {
                AbstractRoom room = AbstractDungeon.getCurrRoom();
                room.monsters = MonsterHelper.getEncounter(MonsterHelper.LVL_1_THUGS_ENC);
                room.rewards.clear();
                room.addRelicToRewards(new LittleRabbit());
                AbstractDungeon.lastCombatMetricKey = MonsterHelper.LVL_1_THUGS_ENC;
                noCardsInRewards = true;
                enterCombatFromImage();
            } else leave();
        }
    }

    public static class Tree extends StoryEvent {
        public static final String ID = "wocai:FallenTree";
        public Tree() {
            super(ID);
            if (player.maxHealth > 3) imageEventText.setDialogOption(text.OPTIONS[0], new DontYouDie());
            else imageEventText.setDialogOption(text.OPTIONS[2], true);
            imageEventText.setDialogOption(text.OPTIONS[1]);
        }
        @Override void resolve(int choice) {
            if (choice == 0 && player.maxHealth > 3) {
                player.decreaseMaxHealth(3);
                receive(new DontYouDie());
            } else {
                player.damage(new DamageInfo(null, 5, DamageInfo.DamageType.HP_LOSS));
                logMetricTakeDamage(ID, "Dodge", 5);
                showProceedScreen(text.DESCRIPTIONS[2]);
            }
        }
    }

    public static class Inheritance extends StoryEvent {
        public static final String ID = "wocai:Transmission";
        public Inheritance() { super(ID); offer(new Successor()); }
        @Override void resolve(int choice) {
            if (choice == 0) obtain(new Successor(), 0);
            else leave();
        }
    }

    public static class Blizzard extends StoryEvent {
        public static final String ID = "wocai:Blizzard";
        public Blizzard() { super(ID); offer(new VirtualMonitor()); }
        @Override void resolve(int choice) {
            if (choice == 0) obtain(new VirtualMonitor(), 0);
            else leave();
        }
    }

    public static class TrueName extends StoryEvent {
        public static final String ID = "wocai:TrueName";

        public TrueName() {
            super(ID);
            imageEventText.setDialogOption(text.OPTIONS[0]);
            imageEventText.setDialogOption(text.OPTIONS[1], new XiaoyinWatch());
        }

        @Override void resolve(int choice) {
            if (choice == 1 && missing(XiaoyinWatch.ID)) {
                obtain(new XiaoyinWatch(), 0);
            } else {
                int before = player.currentHealth;
                player.heal(10);
                logMetricHeal(ID, "Ye Lin", player.currentHealth - before);
                showProceedScreen(text.DESCRIPTIONS[2]);
            }
        }
    }

    public static class Potion extends StoryEvent {
        public static final String ID = "wocai:LoveDrug";
        public Potion() {
            super(ID);
            imageEventText.setDialogOption(text.OPTIONS[0], new LovePotion());
            imageEventText.setDialogOption(text.OPTIONS[1]);
        }
        @Override void resolve(int choice) {
            if (choice == 0) receive(new LovePotion());
            else leave();
        }
    }
}
