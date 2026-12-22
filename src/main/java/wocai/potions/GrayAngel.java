package wocai.potions;

import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.LoseHPAction;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.powers.StrengthPower;

public class GrayAngel extends BasePotion {
    public static final String ID = "wocai:GrayAngel";
    private static final int COST = 4;

    public GrayAngel() {
        super(ID, 4, PotionRarity.UNCOMMON, PotionSize.SPIKY, com.badlogic.gdx.graphics.Color.GRAY.cpy(), null, null);
    }

    @Override public String getDescription() {
        return String.format(DESCRIPTIONS[0], COST, potency);
    }

    @Override public void use(AbstractCreature target) {
        AbstractPlayer p = AbstractDungeon.player;
        addToBot(new LoseHPAction(p, p, COST));
        addToBot(new ApplyPowerAction(p, p, new StrengthPower(p, potency), potency));
    }
}
