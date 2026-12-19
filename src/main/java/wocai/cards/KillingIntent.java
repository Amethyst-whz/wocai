package wocai.cards;

import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import wocai.powers.KillingIntentPower;

public class KillingIntent extends DuelCard {
    public static final String ID = "wocai:KillingIntent";

    public KillingIntent() {
        super(ID, CardType.POWER, CardRarity.UNCOMMON, CardTarget.SELF, 2, false);
    }

    @Override public void use(AbstractPlayer player, AbstractMonster target) {
        if (!player.hasPower(KillingIntentPower.POWER_ID))
            addToBot(new ApplyPowerAction(player, player, new KillingIntentPower(player)));
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeBaseCost(1);
    }
}
