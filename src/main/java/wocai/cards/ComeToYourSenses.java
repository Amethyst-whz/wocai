package wocai.cards;

import com.megacrit.cardcrawl.actions.common.DrawCardAction;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import wocai.enums.YeLinEnums;
import wocai.powers.AimPower;
import wocai.powers.AttackHistory;

public class ComeToYourSenses extends DuelCard implements AimCard {
    public ComeToYourSenses() {
        super("wocai:ComeToYourSenses", CardType.SKILL, CardRarity.COMMON, CardTarget.ALL_ENEMY, 1, YeLinEnums.SHU_SHA);
        baseBlock = block = 5;
        baseMagicNumber = magicNumber = 10;
    }

    @Override public void use(AbstractPlayer player, AbstractMonster target) {
        boolean cover = AttackHistory.count() == 0;
        guard(player);
        addToBot(new DrawCardAction(player, 1));
        if (cover) AimPower.markAll(player, magicNumber);
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeBlock(3);
        upgradeMagicNumber(6);
    }
}
