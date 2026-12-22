package wocai.enums;

import com.evacipated.cardcrawl.modthespire.lib.SpireEnum;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.helpers.CardLibrary; // 新增了图鉴的包

public class YeLinEnums {
    @SpireEnum(name = "WOCAI_YE_LIN")
    public static AbstractCard.CardTags YE_LIN;

    @SpireEnum(name = "WOCAI_XIAO_QIN")
    public static AbstractCard.CardTags XIAO_QIN;

    @SpireEnum(name = "WOCAI_XIONG_YAO_YUE")
    public static AbstractCard.CardTags XIONG_YAO_YUE;

    @SpireEnum(name = "WOCAI_AMY")
    public static AbstractCard.CardTags AMY;

    @SpireEnum(name = "WOCAI_SHU_SHA")
    public static AbstractCard.CardTags SHU_SHA;

    @SpireEnum(name = "WOCAI_ZHUANG_NI")
    public static AbstractCard.CardTags ZHUANG_NI;

    @SpireEnum(name = "WOCAI_GONG_CAI_CAI")
    public static AbstractCard.CardTags GONG_CAI_CAI;

    @SpireEnum(name = "WOCAI_SU_QIAO")
    public static AbstractCard.CardTags SU_QIAO;

    // Story guest. Does not increase the seven partner slots.
    @SpireEnum(name = "WOCAI_XIAO_YIN")
    public static AbstractCard.CardTags XIAO_YIN;

    @SpireEnum(name = "WOCAI_FA_JIN")
    public static AbstractCard.CardTags FA_JIN;

    @SpireEnum(name = "WOCAI_SPECIAL_FA_JIN")
    public static AbstractCard.CardTags SPECIAL_FA_JIN;

    // 1. 角色职业 ID
    @SpireEnum
    public static AbstractPlayer.PlayerClass YELIN;

    // 2. 卡牌颜色 ID
    @SpireEnum(name = "YELIN_RED_COLOR")
    public static AbstractCard.CardColor YELIN_RED;

    // 3. 图鉴分类 ID（解决报错的核心！必须和上面颜色的名字一模一样）
    @SpireEnum(name = "YELIN_RED_COLOR")
    public static CardLibrary.LibraryType YELIN_LIBRARY;
}