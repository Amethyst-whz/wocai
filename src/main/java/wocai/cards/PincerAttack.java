package wocai.cards;

import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

public class PincerAttack extends FaJinAttack {
    public static final String ID = "wocai:PincerAttack";

    public PincerAttack() {
        super(ID, CardRarity.COMMON, false, 1, 8, 10, true);
    }

    private boolean resolving;

    @Override protected int extraDamage(AbstractMonster target) {
        int bonus = super.extraDamage(target);
        if (com.megacrit.cardcrawl.dungeons.AbstractDungeon.actionManager == null) return bonus;
        int previous = played().size() - (resolving ? 2 : 1);
        return bonus + (previous >= 0 && isYeLin(played().get(previous)) ? 5 : 0);
    }

    @Override public void use(AbstractPlayer player, AbstractMonster target) {
        resolving = true;
        try {
            super.use(player, target);
        } finally {
            resolving = false;
        }
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeDamage(3);
        upgradeMagicNumber(4);
    }
}
