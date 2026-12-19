package wocai.cards;

import basemod.abstracts.CustomCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import wocai.block.HuaJinBlock;
import wocai.powers.BerserkerModePower;
import wocai.powers.BerserkerRules;

public class HuaJin extends CustomCard {
    public static final String ID = "wocai:HuaJin";
    private static final CardStrings TEXT = CardCrawlGame.languagePack.getCardStrings(ID);

    public HuaJin() {
        super(ID, TEXT.NAME, "wocai/images/cards/skill/default.png", 1, TEXT.DESCRIPTION,
                CardType.SKILL, CardColor.RED, CardRarity.BASIC, CardTarget.SELF);
        baseBlock = block = 6;
    }

    @Override
    public boolean canUse(AbstractPlayer player, AbstractMonster target) {
        if (!BerserkerRules.canDeflect(BerserkerModePower.level(player))) {
            cantUseMessage = TEXT.EXTENDED_DESCRIPTION[0];
            return false;
        }
        return super.canUse(player, target);
    }

    @Override
    public void use(AbstractPlayer player, AbstractMonster target) {
        if (!BerserkerRules.canDeflect(BerserkerModePower.level(player))) return;
        addToBot(new HuaJinBlock(player, block));
    }

    @Override
    public void upgrade() {
        if (!upgraded) {
            upgradeName();
            upgradeBlock(3);
            initializeDescription();
        }
    }
}
