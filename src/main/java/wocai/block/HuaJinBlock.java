package wocai.block;

import com.badlogic.gdx.graphics.Color;
import com.evacipated.cardcrawl.mod.stslib.blockmods.AbstractBlockModifier;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.AbstractPower;
import wocai.powers.HuaJinPower;

/** StSLib merges identical block types and spends TOP block before ordinary block. */
public class HuaJinBlock extends AbstractBlockModifier {
    private int incoming;

    @Override public Priority priority() { return Priority.TOP; }
    @Override public boolean isInherent() { return true; }
    @Override public AbstractBlockModifier makeCopy() { return new HuaJinBlock(); }
    @Override public Color blockImageColor() { return Color.CYAN.cpy(); }
    @Override public String getName() {
        return CardCrawlGame.languagePack.getPowerStrings(HuaJinPower.POWER_ID).NAME;
    }
    @Override public String getDescription() {
        return CardCrawlGame.languagePack.getPowerStrings(HuaJinPower.POWER_ID).DESCRIPTIONS[0];
    }

    @Override
    public void onAttacked(DamageInfo info, int damage) {
        // StSLib calls this before distributing a hit among block types.
        incoming = info != null && info.type == DamageInfo.DamageType.NORMAL
                && info.owner instanceof AbstractMonster ? damage : 0;
    }

    @Override
    public void onThisBlockDamaged(DamageInfo info, int absorbed) {
        AbstractPower tracker = owner.getPower(HuaJinPower.POWER_ID);
        if (tracker instanceof HuaJinPower) {
            ((HuaJinPower) tracker).resolveHit(incoming, absorbed);
        }
        incoming = 0;
    }
}
