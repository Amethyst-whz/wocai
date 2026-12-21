package wocai.cards;

import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.LoseHPAction;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.VulnerablePower;

public class SeaOfBlood extends DuelCard {
    public static final String ID = "wocai:SeaOfBlood";

    public SeaOfBlood() {
        super(ID, CardType.SKILL, CardRarity.UNCOMMON, CardTarget.ALL_ENEMY, 1, false);
        baseMagicNumber = magicNumber = 3;
        exhaust = true;
    }

    @Override public void use(AbstractPlayer player, AbstractMonster target) {
        addToBot(new LoseHPAction(player, player, magicNumber));
        for (AbstractMonster enemy : AbstractDungeon.getMonsters().monsters) {
            if (!enemy.isDeadOrEscaped() && !enemy.halfDead)
                addToBot(new ApplyPowerAction(enemy, player, new VulnerablePower(enemy, 2, false), 2));
        }
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeMagicNumber(-2);
    }
}
