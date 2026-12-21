package wocai.cards;

import wocai.powers.AmyOrders;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.LoseStrengthPower;
import com.megacrit.cardcrawl.powers.StrengthPower;
import wocai.enums.YeLinEnums;
import wocai.powers.CalmAmyPower;

public class AllOutFire extends DuelCard {
    public static final String ID = "wocai:AllOutFire";

    public AllOutFire() {
        super(ID, CardType.SKILL, CardRarity.UNCOMMON, CardTarget.SELF, 0, YeLinEnums.AMY);
        baseMagicNumber = magicNumber = 2;
        exhaust = true;
    }

    @Override public void use(AbstractPlayer player, AbstractMonster target) {
        addToBot(new ApplyPowerAction(player, player, new StrengthPower(player, magicNumber), magicNumber));
        addToBot(new ApplyPowerAction(player, player, new LoseStrengthPower(player, magicNumber), magicNumber));
        addToBot(CalmAmyPower.issue(player, AmyOrders.Kind.HITS, magicNumber));
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeMagicNumber(1);
    }
}
