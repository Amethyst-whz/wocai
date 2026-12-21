package wocai.cards;

import com.megacrit.cardcrawl.actions.common.DrawCardAction;
import com.megacrit.cardcrawl.actions.common.GainEnergyAction;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import wocai.block.HuaJinBlock;

public class FanTheFlames extends DuelCard {
    public static final String ID = "wocai:FanTheFlames";

    public FanTheFlames() {
        super(ID, CardType.SKILL, CardRarity.UNCOMMON, CardTarget.SELF, 0, false);
        baseMagicNumber = magicNumber = 1;
        exhaust = true;
    }

    @Override public void use(AbstractPlayer player, AbstractMonster target) {
        addToBot(new DrawCardAction(magicNumber));
        if (HuaJinBlock.previousAttackLoss(player) > 0) addToBot(new GainEnergyAction(1));
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeMagicNumber(1);
    }
}
