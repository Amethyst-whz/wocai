package wocai.cards;

import basemod.abstracts.CustomCard;
import com.megacrit.cardcrawl.actions.common.DrawCardAction;
import com.megacrit.cardcrawl.actions.utility.ScryAction;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import wocai.enums.YeLinEnums;

public class Backdoor extends CustomCard {
    public static final String ID = "wocai:Backdoor";
    private static final CardStrings TEXT = CardCrawlGame.languagePack.getCardStrings(ID);

    public Backdoor() {
        super(ID, TEXT.NAME, "wocai/images/cards/skill/default.png", 0, TEXT.DESCRIPTION,
                CardType.SKILL, CardColor.RED, CardRarity.UNCOMMON, CardTarget.SELF);
        tags.add(YeLinEnums.ZHUANG_NI);
        baseMagicNumber = magicNumber = 3;
    }

    @Override public void use(AbstractPlayer player, AbstractMonster target) {
        boolean playedShuSha = AbstractDungeon.actionManager.cardsPlayedThisTurn.stream()
                .anyMatch(card -> card.hasTag(YeLinEnums.SHU_SHA));
        addToBot(new BackdoorScry(magicNumber, playedShuSha));
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeMagicNumber(2);
        initializeDescription();
    }

    private static class BackdoorScry extends ScryAction {
        private boolean started;
        private boolean draw;

        BackdoorScry(int count, boolean playedShuSha) {
            super(count);
            draw = playedShuSha;
        }

        @Override public void update() {
            // Vanilla consumes and clears this selection in update(). Ignore earlier discards.
            if (started && !draw) {
                draw = AbstractDungeon.gridSelectScreen.selectedCards.stream()
                        .anyMatch(card -> card.type == CardType.STATUS || card.type == CardType.CURSE);
            }
            super.update();
            started = true;
            if (isDone && draw) addToTop(new DrawCardAction(AbstractDungeon.player, 1));
        }
    }
}
