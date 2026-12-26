package wocai.cards;

import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.relics.ChemicalX;
import com.megacrit.cardcrawl.ui.panels.EnergyPanel;

public class Lawnmower extends DuelCard {
    public static final String ID = "wocai:Lawnmower";

    public Lawnmower() {
        super(ID, CardType.ATTACK, CardRarity.UNCOMMON, CardTarget.ENEMY, -1, false);
        baseDamage = damage = 8;
        exhaust = true;
    }

    @Override public void use(AbstractPlayer player, AbstractMonster target) {
        int energy = energyOnUse >= 0 ? energyOnUse : EnergyPanel.totalCount;
        int count = energy;
        if (player.hasRelic(ChemicalX.ID)) {
            player.getRelic(ChemicalX.ID).flash();
            count += 2;
        }
        for (int i = 0; i < count; i++) hit(player, target, damage);
        if (!freeToPlayOnce) player.energy.use(energy);
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeDamage(3);
    }
}
