package wocai;

import basemod.BaseMod;
import basemod.interfaces.AddAudioSubscriber;
import basemod.interfaces.EditKeywordsSubscriber;
import basemod.interfaces.EditStringsSubscriber;
import basemod.interfaces.PostInitializeSubscriber;
import wocai.cards.YeLinRewards;
import wocai.util.GeneralUtils;
import wocai.util.KeywordInfo;
import wocai.util.Sounds;
import wocai.util.TextureLoader;
import com.badlogic.gdx.Files;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.backends.lwjgl.LwjglFileHandle;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.utils.GdxRuntimeException;
import com.evacipated.cardcrawl.modthespire.Loader;
import com.evacipated.cardcrawl.modthespire.ModInfo;
import com.evacipated.cardcrawl.modthespire.Patcher;
import com.evacipated.cardcrawl.modthespire.lib.SpireInitializer;
import com.google.gson.Gson;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.localization.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.scannotation.AnnotationDB;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.nio.charset.StandardCharsets;
import java.util.*;

@SpireInitializer
public class WocaiMod implements
        EditStringsSubscriber,
        EditKeywordsSubscriber,
        AddAudioSubscriber,
        PostInitializeSubscriber,
        basemod.interfaces.OnCardUseSubscriber,
        basemod.interfaces.EditCardsSubscriber,
        basemod.interfaces.EditCharactersSubscriber,
        basemod.interfaces.EditRelicsSubscriber{
    public static ModInfo info;
    public static String modID; //Edit your pom.xml to change this
    static { loadModInfo(); }
    private static final String resourcesFolder = checkResourcesPath();
    public static final Logger logger = LogManager.getLogger(modID); //Used to output to the console.

    //This is used to prefix the IDs of various objects like cards and relics,
    //to avoid conflicts between different mods using the same name for things.
    public static String makeID(String id) {
        return modID + ":" + id;
    }

    //This will be called by ModTheSpire because of the @SpireInitializer annotation at the top of the class.
    public static void initialize() {
        new WocaiMod();
    }

    @Override public void receiveCardUsed(com.megacrit.cardcrawl.cards.AbstractCard card) {
        wocai.powers.AimPower.onCardUsed(com.megacrit.cardcrawl.dungeons.AbstractDungeon.player, card);
    }

    public WocaiMod() {
        BaseMod.subscribe(this); //This will make BaseMod trigger all the subscribers at their appropriate times.
        logger.info(modID + " subscribed to BaseMod.");
    }

    @Override
    public void receivePostInitialize() {
        BaseMod.addSaveField("wocai:CreditAccount", new wocai.credit.CreditSave());
        BaseMod.addEvent(new basemod.eventUtil.AddEventParams.Builder(
                wocai.events.ActivityFund.ID, wocai.events.ActivityFund.class)
                .playerClass(wocai.enums.YeLinEnums.YELIN)
                .dungeonID(com.megacrit.cardcrawl.dungeons.Exordium.ID)
                .spawnCondition(wocai.events.ActivityFund::available)
                .create());
        BaseMod.addEvent(new basemod.eventUtil.AddEventParams.Builder(
                wocai.events.ShuShaDinner.ID, wocai.events.ShuShaDinner.class)
                .playerClass(wocai.enums.YeLinEnums.YELIN)
                .dungeonID(com.megacrit.cardcrawl.dungeons.Exordium.ID)
                .create());
        BaseMod.addEvent(new basemod.eventUtil.AddEventParams.Builder(
                wocai.events.KeywordSix.ID, wocai.events.KeywordSix.class)
                .playerClass(wocai.enums.YeLinEnums.YELIN)
                .dungeonID(com.megacrit.cardcrawl.dungeons.TheCity.ID)
                .create());
        wocai.events.StoryEvent.register();
        wocai.potions.AngelShop.register();
        //This loads the image used as an icon in the in-game mods menu.
        Texture badgeTexture = TextureLoader.getTexture(imagePath("badge.png"));
        //Set up the mod information displayed in the in-game mods menu.
        //The information used is taken from your pom.xml file.

        //If you want to set up a config panel, that will be done here.
        //You can find information about this on the BaseMod wiki page "Mod Config and Panel".
        BaseMod.registerModBadge(badgeTexture, info.Name, GeneralUtils.arrToString(info.Authors), info.Description, null);
    }
    /*----------Localization----------*/

    //This is used to load the appropriate localization files based on language.
    private static String getLangString()
    {
        return Settings.language.name().toLowerCase();
    }
    private static final String defaultLanguage = "zhs";

    public static final Map<String, KeywordInfo> keywords = new HashMap<>();

    @Override
    public void receiveEditStrings() {
        /*
            First, load the default localization.
            Then, if the current language is different, attempt to load localization for that language.
            This results in the default localization being used for anything that might be missing.
            The same process is used to load keywords slightly below.
        */
        loadLocalization(defaultLanguage); //no exception catching for default localization; you better have at least one that works.
        if (!defaultLanguage.equals(getLangString()) && Gdx.files.internal(localizationPath(getLangString(), "Keywords.json")).exists()) {
            try {
                loadLocalization(getLangString());
            }
            catch (GdxRuntimeException e) {
                e.printStackTrace();
            }
        }
    }

    private void loadLocalization(String lang) {
        //While this does load every type of localization, most of these files are just outlines so that you can see how they're formatted.
        //Feel free to comment out/delete any that you don't end up using.
        BaseMod.loadCustomStringsFile(CardStrings.class,
                localizationPath(lang, "CardStrings.json"));
        BaseMod.loadCustomStringsFile(CharacterStrings.class,
                localizationPath(lang, "CharacterStrings.json"));
        BaseMod.loadCustomStringsFile(EventStrings.class,
                localizationPath(lang, "EventStrings.json"));
        BaseMod.loadCustomStringsFile(OrbStrings.class,
                localizationPath(lang, "OrbStrings.json"));
        BaseMod.loadCustomStringsFile(PotionStrings.class,
                localizationPath(lang, "PotionStrings.json"));
        BaseMod.loadCustomStringsFile(PowerStrings.class,
                localizationPath(lang, "PowerStrings.json"));
        BaseMod.loadCustomStringsFile(RelicStrings.class,
                localizationPath(lang, "RelicStrings.json"));
        BaseMod.loadCustomStringsFile(UIStrings.class,
                localizationPath(lang, "UIStrings.json"));
    }

    @Override
    public void receiveEditKeywords()
    {
        Gson gson = new Gson();
        String json = Gdx.files.internal(localizationPath(defaultLanguage, "Keywords.json")).readString(String.valueOf(StandardCharsets.UTF_8));
        KeywordInfo[] keywords = gson.fromJson(json, KeywordInfo[].class);
        for (KeywordInfo keyword : keywords) {
            keyword.prep();
            registerKeyword(keyword);
        }

        if (!defaultLanguage.equals(getLangString()) && Gdx.files.internal(localizationPath(getLangString(), "Keywords.json")).exists()) {
            try
            {
                json = Gdx.files.internal(localizationPath(getLangString(), "Keywords.json")).readString(String.valueOf(StandardCharsets.UTF_8));
                keywords = gson.fromJson(json, KeywordInfo[].class);
                for (KeywordInfo keyword : keywords) {
                    keyword.prep();
                    registerKeyword(keyword);
                }
            }
            catch (Exception e)
            {
                logger.warn(modID + " does not support " + getLangString() + " keywords.");
            }
        }
    }

    private void registerKeyword(KeywordInfo info) {
        BaseMod.addKeyword(modID.toLowerCase(), info.PROPER_NAME, info.NAMES, info.DESCRIPTION, info.COLOR);
        if (!info.ID.isEmpty())
        {
            keywords.put(info.ID, info);
        }
    }

    @Override
    public void receiveAddAudio() {
        loadAudio(Sounds.class);
    }

    private static final String[] AUDIO_EXTENSIONS = { ".ogg", ".wav", ".mp3" }; //There are more valid types, but not really worth checking them all here
    private void loadAudio(Class<?> cls) {
        try {
            Field[] fields = cls.getDeclaredFields();
            outer:
            for (Field f : fields) {
                int modifiers = f.getModifiers();
                if (Modifier.isStatic(modifiers) && Modifier.isPublic(modifiers) && f.getType().equals(String.class)) {
                    String s = (String) f.get(null);
                    if (s == null) { //If no defined value, determine path using field name
                        s = audioPath(f.getName());

                        for (String ext : AUDIO_EXTENSIONS) {
                            String testPath = s + ext;
                            if (Gdx.files.internal(testPath).exists()) {
                                s = testPath;
                                BaseMod.addAudio(s, s);
                                f.set(null, s);
                                continue outer;
                            }
                        }
                        throw new Exception("Failed to find an audio file \"" + f.getName() + "\" in " + resourcesFolder + "/audio; check to ensure the capitalization and filename are correct.");
                    }
                    else { //Otherwise, load defined path
                        if (Gdx.files.internal(s).exists()) {
                            BaseMod.addAudio(s, s);
                        }
                        else {
                            throw new Exception("Failed to find audio file \"" + s + "\"; check to ensure this is the correct filepath.");
                        }
                    }
                }
            }
        }
        catch (Exception e) {
            logger.error("Exception occurred in loadAudio: ", e);
        }
    }

    //These methods are used to generate the correct filepaths to various parts of the resources folder.
    public static String localizationPath(String lang, String file) {
        return resourcesFolder + "/localization/" + lang + "/" + file;
    }

    public static String audioPath(String file) {
        return resourcesFolder + "/audio/" + file;
    }
    public static String imagePath(String file) {
        return resourcesFolder + "/images/" + file;
    }
    public static String characterPath(String file) {
        return resourcesFolder + "/images/character/" + file;
    }
    public static String powerPath(String file) {
        return resourcesFolder + "/images/powers/" + file;
    }
    public static String relicPath(String file) {
        return resourcesFolder + "/images/relics/" + file;
    }

    /**
     * Checks the expected resources path based on the package name.
     */
    private static String checkResourcesPath() {
        String name = WocaiMod.class.getName(); //getPackage can be iffy with patching, so class name is used instead.
        int separator = name.indexOf('.');
        if (separator > 0)
            name = name.substring(0, separator);

        FileHandle resources = new LwjglFileHandle(name, Files.FileType.Internal);

        if (!resources.exists()) {
            throw new RuntimeException("\n\tFailed to find resources folder; expected it to be at  \"resources/" + name + "\"." +
                    " Either make sure the folder under resources has the same name as your mod's package, or change the line\n" +
                    "\t\"private static final String resourcesFolder = checkResourcesPath();\"\n" +
                    "\tat the top of the " + WocaiMod.class.getSimpleName() + " java file.");
        }
        if (!resources.child("images").exists()) {
            throw new RuntimeException("\n\tFailed to find the 'images' folder in the mod's 'resources/" + name + "' folder; Make sure the " +
                    "images folder is in the correct location.");
        }
        if (!resources.child("localization").exists()) {
            throw new RuntimeException("\n\tFailed to find the 'localization' folder in the mod's 'resources/" + name + "' folder; Make sure the " +
                    "localization folder is in the correct location.");
        }

        return name;
    }

    /**
     * This determines the mod's ID based on information stored by ModTheSpire.
     */
    private static void loadModInfo() {
        Optional<ModInfo> infos = Arrays.stream(Loader.MODINFOS).filter((modInfo)->{
            AnnotationDB annotationDB = Patcher.annotationDBMap.get(modInfo.jarURL);
            if (annotationDB == null)
                return false;
            Set<String> initializers = annotationDB.getAnnotationIndex().getOrDefault(SpireInitializer.class.getName(), Collections.emptySet());
            return initializers.contains(WocaiMod.class.getName());
        }).findFirst();
        if (infos.isPresent()) {
            info = infos.get();
            modID = info.ID;
        }
        else {
            throw new RuntimeException("Failed to determine mod info/ID based on initializer.");
        }
    }

    @Override
    public void receiveEditCharacters() {
        // 1. 告诉游戏你的专属颜色（完美借用原版战士的红卡底框，这次路径绝对正确！）

        // 2. 告诉游戏你的角色本体（借用原版战士头像占位）
        basemod.BaseMod.addCharacter(
                new wocai.characters.YeLin("叶麟", wocai.enums.YeLinEnums.YELIN),
                "images/ui/charSelect/ironcladButton.png",
                "images/ui/charSelect/ironcladPortrait.jpg",
                wocai.enums.YeLinEnums.YELIN
        );
    }

    @Override
    public void receiveEditCards() {
        // 把叶麟打击塞进游戏的卡池里！
        basemod.BaseMod.addCard(new wocai.cards.Strike_YeLin());
        // 加上这一行：注册化劲！
        basemod.BaseMod.addCard(new wocai.cards.HuaJin());
        BaseMod.addCard(new wocai.cards.BerserkerMode());
        BaseMod.addCard(new wocai.cards.ClearBerserker());
        BaseMod.addCard(new wocai.cards.OpeningStrike());
        BaseMod.addCard(new wocai.cards.DefendYeLin());
        YeLinRewards.register(new wocai.cards.NamelessBullet());
        YeLinRewards.register(new wocai.cards.FlyingStone());
        YeLinRewards.register(new wocai.cards.SleeveDarts());
        YeLinRewards.register(new wocai.cards.HugPillow());
        YeLinRewards.register(new wocai.cards.ComeToYourSenses());
        YeLinRewards.register(new wocai.cards.MedicalLeave());
        YeLinRewards.register(new wocai.cards.OffCenter());
        YeLinRewards.register(new wocai.cards.TwoAlbums());
        YeLinRewards.register(new wocai.cards.CatchThis());
        YeLinRewards.register(new wocai.cards.StockUp());
        YeLinRewards.register(new wocai.cards.EagleEye());
        YeLinRewards.register(new wocai.cards.LoneWolf());
        BaseMod.addCard(new wocai.cards.BeefStew());
        BaseMod.addCard(new wocai.cards.PoliceRevolver());
        BaseMod.addCard(new wocai.cards.LovePotion());
        YeLinRewards.register(new wocai.cards.BloodBluff());
        YeLinRewards.register(new wocai.cards.RunawayMelon());
        YeLinRewards.register(new wocai.cards.AmyCommission());
        YeLinRewards.register(new wocai.cards.PentosStrike());
        YeLinRewards.register(new wocai.cards.DealWithThem());
        YeLinRewards.register(new wocai.cards.JustATip());
        YeLinRewards.register(new wocai.cards.DontYouDie());
        YeLinRewards.register(new wocai.cards.AllOutFire());
        YeLinRewards.register(new wocai.cards.OnlyBodyguard());
        YeLinRewards.register(new wocai.cards.CatchEveryCup());
        YeLinRewards.register(new wocai.cards.Backdoor());

        YeLinRewards.register(new wocai.cards.OneCredit());
        YeLinRewards.register(new wocai.cards.WindmillKick());
        YeLinRewards.register(new wocai.cards.Lawnmower());
        YeLinRewards.register(new wocai.cards.BreakIn());
        YeLinRewards.register(new wocai.cards.BoneBreakingKick());
        YeLinRewards.register(new wocai.cards.KneeStrike());
        YeLinRewards.register(new wocai.cards.CalmDownAmy());
        YeLinRewards.register(new wocai.cards.KnowingLook());
        YeLinRewards.register(new wocai.cards.LaserSight());
        YeLinRewards.register(new wocai.cards.OpeningGambit());
        YeLinRewards.register(new wocai.cards.FlyingDance());
        YeLinRewards.register(new wocai.cards.SeaOfBlood());
        YeLinRewards.register(new wocai.cards.NumbPain());
        YeLinRewards.register(new wocai.cards.Unstoppable());
        YeLinRewards.register(new wocai.cards.EasyToFool());
        YeLinRewards.register(new wocai.cards.RedirectForce());
        YeLinRewards.register(new wocai.cards.PoliceThrow());
        YeLinRewards.register(new wocai.cards.BorrowForce());
        YeLinRewards.register(new wocai.cards.CollateralDamage());
        YeLinRewards.register(new wocai.cards.Instinct());
        YeLinRewards.register(new wocai.cards.Sparring());
        YeLinRewards.register(new wocai.cards.JointLock());
        YeLinRewards.register(new wocai.cards.QuickChop());
        YeLinRewards.register(new wocai.cards.Diversion());
        YeLinRewards.register(new wocai.cards.DiaryHero());
        YeLinRewards.register(new wocai.cards.ChalkTip());
        YeLinRewards.register(new wocai.cards.LeftAndRight());
        YeLinRewards.register(new wocai.cards.SafeExtraction());
        YeLinRewards.register(new wocai.cards.KillingIntent());
        YeLinRewards.register(new wocai.cards.LegSweep());
        YeLinRewards.register(new wocai.cards.HumanShield());
        YeLinRewards.register(new wocai.cards.Blackout());
        YeLinRewards.register(new wocai.cards.LastStand());
        YeLinRewards.register(new wocai.cards.FiveTigers());
        YeLinRewards.register(new wocai.cards.RageRelease());
        YeLinRewards.register(new wocai.cards.YieldForce());
        YeLinRewards.register(new wocai.cards.CounterMove());
        YeLinRewards.register(new wocai.cards.DelayedCounter());
        YeLinRewards.register(new wocai.cards.FarmersFists());
        YeLinRewards.register(new wocai.cards.FistOfFury());
        YeLinRewards.register(new wocai.cards.IronBridge());
        YeLinRewards.register(new wocai.cards.FiveStepRetreat());
        YeLinRewards.register(new wocai.cards.RibKick());
        YeLinRewards.register(new wocai.cards.PenetratingPalm());
        YeLinRewards.register(new wocai.cards.Intercept());
        YeLinRewards.register(new wocai.cards.YieldToForce());
        YeLinRewards.register(new wocai.cards.EndlessFlow());
        YeLinRewards.register(new wocai.cards.CommanderAmy());
        YeLinRewards.register(new wocai.cards.SideBySide());
        YeLinRewards.register(new wocai.cards.MayICapture());
        YeLinRewards.register(new wocai.cards.KillerSerenade());
        YeLinRewards.register(new wocai.cards.QuietPrayer());
        BaseMod.addCard(new wocai.cards.LawOfAttraction());
        BaseMod.addCard(new wocai.cards.WishGranted());
        BaseMod.addCard(new wocai.cards.ResidentProgram());
    }

    @Override
    public void receiveEditRelics() {
        // 告诉游戏把这个遗物加进池子里（设为 SHARED 通用池，防止因为职业颜色问题报错）
        BaseMod.addRelic(new wocai.relics.BlueBalloon(), basemod.helpers.RelicType.SHARED);
        BaseMod.addRelic(new wocai.relics.PurpleHippo(), basemod.helpers.RelicType.SHARED);
        BaseMod.addRelic(new wocai.relics.XiaoyinWatch(), basemod.helpers.RelicType.SHARED);
        BaseMod.addRelic(new wocai.relics.ArcadeToken(), basemod.helpers.RelicType.SHARED);
        BaseMod.addRelic(new wocai.relics.CenturionKnife(), basemod.helpers.RelicType.SHARED);
        BaseMod.addRelic(new wocai.relics.HeartStone(), basemod.helpers.RelicType.SHARED);
        BaseMod.addRelic(new wocai.relics.PrototypeScarf(), basemod.helpers.RelicType.SHARED);
        BaseMod.addRelic(new wocai.relics.OldPhotographs(), basemod.helpers.RelicType.SHARED);
        BaseMod.addRelic(new wocai.relics.PlasticRing(), basemod.helpers.RelicType.SHARED);
        BaseMod.addRelic(new wocai.relics.Successor(), basemod.helpers.RelicType.SHARED);
        BaseMod.addRelic(new wocai.relics.LittleRabbit(), basemod.helpers.RelicType.SHARED);
        BaseMod.addRelic(new wocai.relics.VirtualMonitor(), basemod.helpers.RelicType.SHARED);
        BaseMod.addRelic(new wocai.relics.BlackGoldCard(), basemod.helpers.RelicType.SHARED);
        BaseMod.addRelic(new wocai.relics.AmyPanties(), basemod.helpers.RelicType.SHARED);
        BaseMod.addRelic(new wocai.relics.BorrowedImage(), basemod.helpers.RelicType.SHARED);
        basemod.BaseMod.addRelic(new wocai.relics.YeLin_Relic(), basemod.helpers.RelicType.SHARED);
    }
}
