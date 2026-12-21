package wocai.cards;

import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import wocai.powers.DiversionPower;

public class Diversion extends DeflectionCard {
    public static final String ID = "wocai:Diversion";

    public Diversion() {
        super(ID, CardType.SKILL, CardRarity.UNCOMMON, CardTarget.SELF, 1, true);
        baseBlock = block = 7;
    }

    @Override public void use(AbstractPlayer player, AbstractMonster target) {
        deflect(player, false);
        if (!player.hasPower(ID)) addToBot(new ApplyPowerAction(player, player, new DiversionPower(player)));
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeBlock(3);
    }
}
