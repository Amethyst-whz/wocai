package wocai.cards;

import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import wocai.powers.FaJinCountPower;

public class RibKick extends FaJinAttack {
    public RibKick() {
        super("wocai:RibKick", CardRarity.UNCOMMON, false, 1, 6, 4, true);
    }

    @Override public boolean freeToPlay() {
        return super.freeToPlay() || (AbstractDungeon.player != null
                && AbstractDungeon.player.hand.contains(this) && canRelease(AbstractDungeon.player)
                && FaJinCountPower.balance(AbstractDungeon.player) > 0);
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeDamage(2);
        upgradeMagicNumber(2);
    }
}
