package wocai.cards;

import com.megacrit.cardcrawl.actions.common.GainBlockAction;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import wocai.enums.YeLinEnums;

public class DefendYeLin extends CharacterCard {
    public static final String ID = "wocai:DefendYeLin";
    private static final CardStrings TEXT = CardCrawlGame.languagePack.getCardStrings(ID);

    public DefendYeLin() {
        super(ID, TEXT.NAME, "wocai/images/cards/skill/default.png", 1, TEXT.DESCRIPTION,
                CardType.SKILL, CardColor.RED, CardRarity.BASIC, CardTarget.SELF, YeLinEnums.YE_LIN);
        baseBlock = block = 5;
        tags.add(CardTags.STARTER_DEFEND);
    }

    @Override public void use(AbstractPlayer player, AbstractMonster target) {
        addToBot(new GainBlockAction(player, player, block));
    }

    @Override public void upgrade() {
        if (!upgraded) {
            upgradeName();
            upgradeBlock(3);
        }
    }
}
