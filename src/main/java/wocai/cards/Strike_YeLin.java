package wocai.cards;

import basemod.abstracts.CustomCard;
import wocai.enums.YeLinEnums;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.DamageAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

public class Strike_YeLin extends CustomCard {
    public static final String ID = "wocai:Strike_YeLin"; // 卡牌的身份证号
    public static final String NAME = "叶麟打击"; // 卡牌名字
    public static final String DESCRIPTION = "造成 !D! 点伤害。"; // !D! 会自动读取下方的 damage 数值
    public static final String IMG_PATH = "wocai/images/badge.png";
    public static final int COST = 1; // 费用 1

    public Strike_YeLin() {
        // 重点：这里的颜色我们填上了 YeLinEnums.YELIN_RED ！它终于属于你了！
        super(ID, NAME, IMG_PATH, COST, DESCRIPTION, CardType.ATTACK, AbstractCard.CardColor.RED, CardRarity.BASIC, CardTarget.ENEMY);
        this.baseDamage = 6; // 基础伤害 6

        // 加上这两个标签，游戏才会认出这是一张“基础打击牌”（比如完美打击的加成、潘多拉魔盒的替换都需要这个标签）
        this.tags.add(CardTags.STRIKE);
        this.tags.add(CardTags.STARTER_STRIKE);
    }

    // 当你打出这张牌时，发生什么？
    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        // 给怪物造成伤害，并播放一个“斜向斩击”的动画特效
        addToBot(new DamageAction(m, new DamageInfo(p, this.damage, this.damageTypeForTurn), AbstractGameAction.AttackEffect.SLASH_DIAGONAL));
    }

    // 铁匠铺升级的效果
    @Override
    public void upgrade() {
        if (!this.upgraded) {
            upgradeName(); // 名字变成“叶麟打击+”
            upgradeDamage(3); // 伤害 +3（变成 9 伤）
        }
    }
}