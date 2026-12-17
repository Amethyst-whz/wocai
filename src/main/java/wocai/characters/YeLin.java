package wocai.characters;

import basemod.abstracts.CustomPlayer;
import basemod.animations.SpineAnimation;
import wocai.enums.YeLinEnums;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.core.EnergyManager;
import com.megacrit.cardcrawl.helpers.FontHelper;
import com.megacrit.cardcrawl.helpers.ScreenShake;
import com.megacrit.cardcrawl.screens.CharSelectInfo;

import java.util.ArrayList;

public class YeLin extends CustomPlayer {
    // === 【你可以随意修改的数值区】 ===
    public static final int ENERGY_PER_TURN = 3; // 每回合基础费用
    public static final int STARTING_HP = 75;    // 初始血量
    public static final int MAX_HP = 75;         // 最大血量
    public static final int STARTING_GOLD = 99;  // 初始金币
    public static final int CARD_DRAW = 5;       // 每回合抽牌数

    // 临时借用原版机器人的能量球贴图，防止游戏崩溃
    public static final String[] orbTextures = {
            "images/ui/topPanel/blue/1.png", "images/ui/topPanel/blue/2.png", "images/ui/topPanel/blue/3.png",
            "images/ui/topPanel/blue/4.png", "images/ui/topPanel/blue/5.png", "images/ui/topPanel/blue/border.png",
            "images/ui/topPanel/blue/1d.png", "images/ui/topPanel/blue/2d.png", "images/ui/topPanel/blue/3d.png",
            "images/ui/topPanel/blue/4d.png", "images/ui/topPanel/blue/5d.png"
    };

    public YeLin(String name, PlayerClass setClass) {
        // 1. 设置能量球和待机动画（借用战士的）
        super(name, setClass, orbTextures, "images/ui/topPanel/energyBlueVFX.png", null,
                new SpineAnimation("images/characters/ironclad/idle/skeleton.atlas", "images/characters/ironclad/idle/skeleton.json", 1.0f));

        // 2. 【最关键的一步：注入肉体！】设置篝火背影、尸体图、属性面板、以及长宽为 220x290 的碰撞箱
        initializeClass(null,
                "images/characters/ironclad/shoulder2.png", // 篝火休息背影
                "images/characters/ironclad/shoulder.png", // 篝火打铁背影
                "images/characters/ironclad/corpse.png", // 死亡时的尸体图
                getLoadout(), // 加载你的初始属性（血量、金币等）
                20.0F, -10.0F, 220.0F, 290.0F, // 角色的物理碰撞箱（X偏移, Y偏移, 宽度, 高度）
                new EnergyManager(ENERGY_PER_TURN)); // 绑定能量系统
    }

    // === 【选人界面的角色介绍】 ===
    @Override
    public CharSelectInfo getLoadout() {
        return new CharSelectInfo("叶麟 (YeLin)", "",
                STARTING_HP, MAX_HP, 0, STARTING_GOLD, CARD_DRAW, this, this.getStartingRelics(),
                this.getStartingDeck(), false);
    }

    // === 【开局自带的卡牌】 ===
    @Override
    public ArrayList<String> getStartingDeck() {
        ArrayList<String> retVal = new ArrayList<>();
        // 5张打击 (假设你叫 Strike_YeLin，没写就用原版 Strike_R)
        retVal.add("wocai:Strike_YeLin");
        retVal.add("wocai:Strike_YeLin");
        retVal.add("wocai:Strike_YeLin");
        retVal.add("wocai:Strike_YeLin");
        retVal.add("wocai:Strike_YeLin");

        // 5张防御 (暂时用战士的防御占位)
        retVal.add("Defend_R");
        retVal.add("Defend_R");
        retVal.add("Defend_R");
        retVal.add("Defend_R");
        retVal.add("Defend_R");

        // 【王牌登场】：把化劲加入初始卡组！
        retVal.add("wocai:HuaJin");

        return retVal;
    }

    // === 【开局自带的遗物】 ===
    @Override
    public ArrayList<String> getStartingRelics() {
        ArrayList<String> retVal = new ArrayList<>();
        // 关键：这里填的是你的专属遗物 ID！
        retVal.add("wocai:YeLin_Relic");
        return retVal;
    }

    // ------------------------------------------------------------------------
    // 下面是一大堆游戏底层要求的设置（比如字体颜色、特效颜色等），你现在【完全不需要看】，放在这里就行
    // ------------------------------------------------------------------------
    @Override public void doCharSelectScreenSelectEffect() { CardCrawlGame.sound.playA("ATTACK_DAGGER_1", 1.25f); CardCrawlGame.screenShake.shake(ScreenShake.ShakeIntensity.LOW, ScreenShake.ShakeDur.SHORT, false); }
    @Override public String getCustomModeCharacterButtonSoundKey() { return "ATTACK_DAGGER_1"; }
    @Override public int getAscensionMaxHPLoss() { return 5; }
    @Override public AbstractCard.CardColor getCardColor() { return AbstractCard.CardColor.RED; }
    @Override public Color getCardTrailColor() { return Color.RED; }
    @Override public BitmapFont getEnergyNumFont() { return FontHelper.energyNumFontRed; }
    @Override public String getLocalizedCharacterName() { return "叶麟"; }
    @Override public AbstractCard getStartCardForEvent() { return null; }
    @Override public String getTitle(PlayerClass playerClass) { return "叶麟"; }
    @Override public AbstractPlayer newInstance() { return new YeLin(this.name, this.chosenClass); }
    @Override public Color getCardRenderColor() { return Color.RED; }
    @Override public Color getSlashAttackColor() { return Color.RED; }
    @Override public AbstractGameAction.AttackEffect[] getSpireHeartSlashEffect() { return new AbstractGameAction.AttackEffect[]{AbstractGameAction.AttackEffect.SLASH_HEAVY, AbstractGameAction.AttackEffect.FIRE, AbstractGameAction.AttackEffect.SLASH_DIAGONAL, AbstractGameAction.AttackEffect.SLASH_HEAVY, AbstractGameAction.AttackEffect.FIRE, AbstractGameAction.AttackEffect.SLASH_DIAGONAL}; }
    @Override public String getSpireHeartText() { return "准备迎接夜林的审判..."; }
    @Override public String getVampireText() { return "避难所？"; }
}