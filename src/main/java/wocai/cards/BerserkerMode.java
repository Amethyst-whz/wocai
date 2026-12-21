package wocai.cards;

import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import wocai.enums.YeLinEnums;
import wocai.powers.BerserkerModePower;
import wocai.powers.BerserkerRules;

public class BerserkerMode extends CharacterCard {
    public static final String ID = "wocai:BerserkerMode";
    private static final CardStrings TEXT = CardCrawlGame.languagePack.getCardStrings(ID);

    public BerserkerMode() {
        super(ID, TEXT.NAME, "wocai/images/cards/skill/default.png", 1, TEXT.DESCRIPTION,
                CardType.SKILL, CardColor.RED, CardRarity.SPECIAL, CardTarget.SELF, YeLinEnums.YE_LIN);
        selfRetain = true;
        exhaust = true;
    }

    @Override public boolean canUse(AbstractPlayer player, AbstractMonster target) {
        int played = AbstractDungeon.actionManager == null ? 0 : AbstractDungeon.actionManager.cardsPlayedThisTurn.size();
        boolean active = BerserkerModePower.active(player);
        if (!BerserkerRules.canStart(active, played)) {
            cantUseMessage = TEXT.EXTENDED_DESCRIPTION[active ? 1 : 0];
            return false;
        }
        return super.canUse(player, target);
    }

    @Override public void use(AbstractPlayer player, AbstractMonster target) {
        // Also guard forced plays that bypass canUse.
        if (AbstractDungeon.actionManager.cardsPlayedThisTurn.size() <= 1 && !BerserkerModePower.active(player))
            addToBot(new ApplyPowerAction(player, player, new BerserkerModePower(player)));
    }

    @Override public void upgrade() {
        if (!upgraded) {
            upgradeName();
            upgradeBaseCost(0);
        }
    }
}
