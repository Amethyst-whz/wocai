package wocai.cards;

import com.megacrit.cardcrawl.actions.common.HealAction;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import wocai.enums.YeLinEnums;

public class WishGranted extends DuelCard {
    public static final String ID = "wocai:WishGranted";

    public WishGranted() {
        super(ID, CardType.SKILL, CardRarity.SPECIAL, CardTarget.SELF, 1, YeLinEnums.GONG_CAI_CAI);
        exhaust = true;
        tags.add(CardTags.HEALING);
        baseMagicNumber = magicNumber = 8;
    }

    @Override public void use(AbstractPlayer player, AbstractMonster target) {
        addToBot(new HealAction(player, player, magicNumber));
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeMagicNumber(4);
    }
}
