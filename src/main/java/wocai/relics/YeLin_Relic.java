package wocai.relics;

import basemod.abstracts.CustomRelic;
import wocai.util.TextureLoader; // <--- 必须有这个，用来加载你自己的图
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.powers.MetallicizePower;

public class YeLin_Relic extends CustomRelic {
    public static final String ID = "wocai:YeLin_Relic";

    // 指向你的擎天柱主图
    public static final String IMG = "wocai/images/relics/yelin.png";

    public YeLin_Relic() {
        // 核心修复：把写死的 circlet 删掉，用 TextureLoader 去读你的擎天柱！
        super(ID, TextureLoader.getTexture(IMG), RelicTier.STARTER, LandingSound.MAGICAL);
    }

    // 遗物的文本描述
    @Override
    public String getUpdatedDescription() {
        return "在每场战斗开始时，获得 #b4 点 #y金属化 。";
    }

    // 战斗开始时触发
    @Override
    public void atBattleStart() {
        flash();
        addToTop(new ApplyPowerAction(AbstractDungeon.player, AbstractDungeon.player, new MetallicizePower(AbstractDungeon.player, 4), 4));
    }
}