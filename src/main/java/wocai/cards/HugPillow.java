package wocai.cards;

import basemod.abstracts.CustomCard;
import com.megacrit.cardcrawl.actions.common.GainBlockAction;
import com.megacrit.cardcrawl.actions.unique.RemoveDebuffsAction;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

public class HugPillow extends CustomCard {
    public static final String ID = "wocai:HugPillow";
    private static final CardStrings TEXT = CardCrawlGame.languagePack.getCardStrings(ID);

    public HugPillow() {
        super(ID, TEXT.NAME, "wocai/images/cards/skill/default.png", 2, TEXT.DESCRIPTION,
                CardType.SKILL, CardColor.RED, CardRarity.UNCOMMON, CardTarget.SELF);
        tags.add(wocai.enums.YeLinEnums.SHU_SHA);
        baseBlock = block = 8;
        exhaust = true;
    }

    @Override public void use(AbstractPlayer player, AbstractMonster target) {
        addToBot(new GainBlockAction(player, player, block));
        addToBot(new RemoveDebuffsAction(player));
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeBaseCost(1);
    }
}
