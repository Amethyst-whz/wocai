package wocai.cards;

import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import wocai.block.HuaJinBlock;
import wocai.powers.BerserkerModePower;
import wocai.powers.BerserkerRules;
import wocai.powers.SparringPower;

abstract class DeflectionCard extends DuelCard {
    DeflectionCard(String id, CardType type, CardRarity rarity, CardTarget target, int cost, boolean xiaoqin) {
        super(id, type, rarity, target, cost, xiaoqin);
    }

    @Override public boolean canUse(AbstractPlayer player, AbstractMonster target) {
        if (!BerserkerRules.canDeflect(BerserkerModePower.level(player))) {
            cantUseMessage = CardCrawlGame.languagePack.getCardStrings("wocai:HuaJin").EXTENDED_DESCRIPTION[0];
            return false;
        }
        return super.canUse(player, target);
    }

    protected void deflect(AbstractPlayer player, boolean starter) {
        if (BerserkerRules.canDeflect(BerserkerModePower.level(player)))
            addToBot(new HuaJinBlock(player, block + SparringPower.consume(player), starter));
    }
}
