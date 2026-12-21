package wocai.cards;

import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import wocai.enums.YeLinEnums;
import wocai.powers.CalmAmyPower;

public class CalmDownAmy extends DuelCard {
    public CalmDownAmy() {
        super("wocai:CalmDownAmy", CardType.SKILL, CardRarity.COMMON, CardTarget.SELF, 1, YeLinEnums.XIONG_YAO_YUE);
        baseBlock = block = 6;
    }

    @Override public void use(AbstractPlayer player, AbstractMonster target) {
        guard(player);
        addToBot(CalmAmyPower.assist(player));
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeBlock(3);
    }
}
