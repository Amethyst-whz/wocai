package wocai.powers;

import com.megacrit.cardcrawl.actions.common.ReducePowerAction;
import com.megacrit.cardcrawl.actions.common.RemoveSpecificPowerAction;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.localization.PowerStrings;
import com.megacrit.cardcrawl.powers.AbstractPower;

public class HuaJinPower extends AbstractPower {
    public static final String POWER_ID = "wocai:HuaJinPower"; // 能力身份证
    private static final PowerStrings powerStrings = CardCrawlGame.languagePack.getPowerStrings(POWER_ID);
    public static final String NAME = powerStrings.NAME;
    public static final String[] DESCRIPTIONS = powerStrings.DESCRIPTIONS;

    public HuaJinPower(AbstractCreature owner, int amount) {
        this.name = NAME;
        this.ID = POWER_ID;
        this.owner = owner;
        this.amount = amount;
        this.type = PowerType.BUFF; // 这是一个正面 Buff
        this.isTurnBased = true; // 告诉游戏这是一个和回合挂钩的能力

        // 【精髓所在】：直接白嫖原版“缓冲 (Buffer)”的绿色护盾图标！
        this.loadRegion("buffer");

        updateDescription();
    }

    // 每次层数变化时，更新文本描述
    @Override
    public void updateDescription() {
        if (this.amount == 1) {
            this.description = DESCRIPTIONS[0];
        } else {
            this.description = DESCRIPTIONS[1] + this.amount + DESCRIPTIONS[2];
        }
    }

    // === 机制 1：缓冲的减伤机制 ===
    // 当你受到伤害时，这个方法会被触发
    @Override
    public int onAttackedToChangeDamage(DamageInfo info, int damageAmount) {
        // 如果伤害大于 0，说明真要掉血了
        if (damageAmount > 0) {
            this.flash(); // 图标闪烁一下，表示触发了化劲！
            // 消耗 1 层化劲
            addToTop(new ReducePowerAction(this.owner, this.owner, this.ID, 1));
            // 把受到的伤害强行归零！
            return 0;
        }
        return damageAmount;
    }

    // === 机制 2：临时的销毁机制 ===
    // 在回合结束时触发
    @Override
    public void atEndOfRound() {
        this.flash();
        // 直接把这个能力从玩家身上连根拔除
        addToBot(new RemoveSpecificPowerAction(this.owner, this.owner, this.ID));
    }
}