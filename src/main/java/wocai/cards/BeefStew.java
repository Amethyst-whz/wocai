package wocai.cards;

import basemod.abstracts.CustomCard;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.HealAction;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

public class BeefStew extends CustomCard {
    public static final String ID = "wocai:BeefStew";
    private static final CardStrings TEXT = CardCrawlGame.languagePack.getCardStrings(ID);

    public BeefStew() {
        super(ID, TEXT.NAME, "wocai/images/cards/skill/default.png", 1, TEXT.DESCRIPTION,
                CardType.SKILL, CardColor.COLORLESS, CardRarity.SPECIAL, CardTarget.SELF);
        tags.add(wocai.enums.YeLinEnums.SHU_SHA);
        baseMagicNumber = magicNumber = 2;
        exhaust = true;
        tags.add(CardTags.HEALING);
    }

    @Override public void use(AbstractPlayer player, AbstractMonster target) {
        addToBot(new HealAction(player, player, magicNumber));
        addToBot(new AbstractGameAction() {
            @Override public void update() {
                player.increaseMaxHp(2, true);
                isDone = true;
            }
        });
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeMagicNumber(2);
        initializeDescription();
    }
}
