package wocai.cards;

import com.megacrit.cardcrawl.actions.common.GainBlockAction;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import wocai.block.HuaJinBlock;
import wocai.powers.BerserkerModePower;

abstract class DeflectionCard extends DuelCard {
    DeflectionCard(String id, CardType type, CardRarity rarity, CardTarget target, int cost, boolean xiaoqin) {
        super(id, type, rarity, target, cost, xiaoqin);
    }

    protected void deflect(AbstractPlayer player, boolean starter) {
        if (!BerserkerModePower.uncontrolled(player)) {
            addToBot(new HuaJinBlock(player, block, starter));
        } else {
            addToBot(new GainBlockAction(player, player, block));
        }
    }
}
