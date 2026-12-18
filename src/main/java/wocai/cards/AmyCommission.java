package wocai.cards;

import basemod.abstracts.CustomCard;
import com.megacrit.cardcrawl.actions.common.GainBlockAction;
import com.megacrit.cardcrawl.actions.common.GainGoldAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import wocai.enums.YeLinEnums;

public class AmyCommission extends CustomCard {
    public static final String ID = "wocai:AmyCommission";
    private static final CardStrings TEXT = CardCrawlGame.languagePack.getCardStrings(ID);

    public AmyCommission() {
        super(ID, TEXT.NAME, "wocai/images/cards/skill/default.png", 0, TEXT.DESCRIPTION,
                CardType.SKILL, CardColor.RED, CardRarity.UNCOMMON, CardTarget.SELF);
        tags.add(YeLinEnums.AMY);
        baseBlock = block = 4;
        exhaust = true;
    }

    @Override public void use(AbstractPlayer player, AbstractMonster target) {
        addToBot(new GainBlockAction(player, player, block));
        // GameActionManager has already appended this play, even on a replay.
        java.util.List<AbstractCard> played = AbstractDungeon.actionManager.cardsPlayedThisTurn;
        int gold = 0;
        for (int i = played.size() - 2; i >= 0 && gold < 15; i--) {
            if (played.get(i).type == CardType.SKILL) gold += 5;
        }
        if (gold > 0) addToBot(new GainGoldAction(gold));
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeBlock(3);
    }
}
