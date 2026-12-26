package wocai.cards;

import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

public class DiaryHero extends DuelCard {
    public static final String ID = "wocai:DiaryHero";

    public DiaryHero() {
        super(ID, CardType.ATTACK, CardRarity.UNCOMMON, CardTarget.ENEMY, 2, true);
        baseDamage = damage = 12;
        baseMagicNumber = magicNumber = 6;
    }

    @Override public void use(AbstractPlayer player, AbstractMonster target) {
        hit(player, target, damage);
        int remaining = 2;
        for (AbstractMonster other : AbstractDungeon.getMonsters().monsters) {
            if (other != target && !other.isDeadOrEscaped() && !other.halfDead) {
                hit(player, other, secondaryDamage(other, magicNumber));
                if (--remaining == 0) break;
            }
        }
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeDamage(4);
        upgradeMagicNumber(2);
    }
}
