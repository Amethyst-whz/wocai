package wocai.cards;

import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import wocai.enums.YeLinEnums;
import wocai.powers.MedicalLeavePower;

public class MedicalLeave extends DuelCard {
    public static final String ID = "wocai:MedicalLeave";

    public MedicalLeave() {
        super(ID, CardType.SKILL, CardRarity.UNCOMMON, CardTarget.SELF, 1, YeLinEnums.SHU_SHA);
        baseBlock = block = 50;
        exhaust = true;
    }

    @Override public boolean canUse(AbstractPlayer player, AbstractMonster target) {
        if (!super.canUse(player, target)) return false;
        if (played().stream().noneMatch(c -> c.type == CardType.ATTACK)) return true;
        cantUseMessage = CardCrawlGame.languagePack.getCardStrings(ID).EXTENDED_DESCRIPTION[0];
        return false;
    }

    @Override public void use(AbstractPlayer player, AbstractMonster target) {
        guard(player);
        addToBot(new ApplyPowerAction(player, player, new MedicalLeavePower(player)));
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeBlock(10);
    }
}
