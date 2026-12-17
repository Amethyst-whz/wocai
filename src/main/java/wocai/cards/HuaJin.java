package wocai.cards;

import basemod.abstracts.CustomCard;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import wocai.powers.HuaJinPower; // <--- 引入你刚才写的化劲能力

public class HuaJin extends CustomCard {
    public static final String ID = "wocai:HuaJin";
    private static final CardStrings cardStrings = CardCrawlGame.languagePack.getCardStrings(ID);
    public static final String NAME = cardStrings.NAME;
    public static final String DESCRIPTION = cardStrings.DESCRIPTION;
    public static final String IMG_PATH = "wocai/images/badge.png"; // 绝对安全的占位图
    private static final int COST = 1; // 1费

    public HuaJin() {
        // 卡牌颜色先用 RED，稀有度设为 BASIC（基础牌）
        super(ID, NAME, IMG_PATH, COST, DESCRIPTION, CardType.SKILL, CardColor.RED, CardRarity.BASIC, CardTarget.SELF);

        // 核心机制：一行代码搞定“保留”和“消耗”！
        this.selfRetain = true; // 保留（回合结束时不丢弃）
        this.exhaust = true;    // 消耗（打出后移出本局游戏）
        this.baseMagicNumber = 1;
        this.magicNumber = this.baseMagicNumber;
    }

    // 打出这张牌时发生的事情
    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        // 【核心改变】：把以前写死的“1”，换成这张牌当前的“this.magicNumber”。
        // 这样以后做卡牌升级代码时，只需要改 baseMagicNumber 就行了。
        addToBot(new ApplyPowerAction(p, p, new HuaJinPower(p, this.magicNumber), this.magicNumber));
    }

    // 升级效果（比如升级后变成 0 费，你以后可以慢慢调）
    @Override
    public void upgrade() {
        if (!this.upgraded) {
            upgradeName();
            upgradeBaseCost(0); // 暂定升级后变成 0 费
            initializeDescription();
        }
    }
}