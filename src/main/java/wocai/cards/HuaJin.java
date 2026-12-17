package wocai.cards;

import basemod.abstracts.CustomCard;
import com.evacipated.cardcrawl.mod.stslib.actions.common.GainCustomBlockAction;
import com.evacipated.cardcrawl.mod.stslib.blockmods.BlockModContainer;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import wocai.block.HuaJinBlock;
import wocai.powers.HuaJinPower;

public class HuaJin extends CustomCard {
    public static final String ID = "wocai:HuaJin";
    private static final CardStrings TEXT = CardCrawlGame.languagePack.getCardStrings(ID);

    public HuaJin() {
        super(ID, TEXT.NAME, "wocai/images/cards/skill/default.png", 1, TEXT.DESCRIPTION,
                CardType.SKILL, CardColor.RED, CardRarity.BASIC, CardTarget.SELF);
        baseBlock = block = 6;
    }

    @Override
    public void use(AbstractPlayer player, AbstractMonster target) {
        addToBot(new ApplyPowerAction(player, player, new HuaJinPower(player), 1));
        addToBot(new GainCustomBlockAction(new BlockModContainer(this, new HuaJinBlock()), player, block));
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
