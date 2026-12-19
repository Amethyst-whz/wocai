package wocai.cards;

import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import wocai.enums.YeLinEnums;
import wocai.powers.HomeworkPower;

public class CopyHomework extends DuelCard {
    public static final String ID = "wocai:CopyHomework";

    public CopyHomework() {
        super(ID, CardType.SKILL, CardRarity.UNCOMMON, CardTarget.SELF, 1, YeLinEnums.GONG_CAI_CAI);
        exhaust = true;
    }

    private static boolean eligible(AbstractCard card) {
        return card.type == CardType.SKILL && !ID.equals(card.cardID);
    }

    @Override public boolean canUse(AbstractPlayer player, AbstractMonster target) {
        if (!super.canUse(player, target)) return false;
        if (player.hand.group.stream().anyMatch(CopyHomework::eligible)) return true;
        cantUseMessage = CardCrawlGame.languagePack.getCardStrings(ID).EXTENDED_DESCRIPTION[1];
        return false;
    }

    @Override public void use(AbstractPlayer player, AbstractMonster target) {
        addToBot(new CaiCaiChoice(player, ID, CopyHomework::eligible,
                card -> HomeworkPower.remember(player, card)));
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeBaseCost(0);
    }
}
