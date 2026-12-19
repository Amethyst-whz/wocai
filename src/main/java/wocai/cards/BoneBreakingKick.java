package wocai.cards;

import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.VulnerablePower;

public class BoneBreakingKick extends DuelCard {
    public static final String ID = "wocai:BoneBreakingKick";

    public BoneBreakingKick() {
        super(ID, CardType.ATTACK, CardRarity.UNCOMMON, CardTarget.ENEMY, 2, false);
        baseDamage = damage = 13;
    }

    @Override public void use(AbstractPlayer player, AbstractMonster target) {
        hit(player, target, damage);
        addToBot(new ApplyPowerAction(target, player, new VulnerablePower(target, 2, false), 2));
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeDamage(4);
    }
}
