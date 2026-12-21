package wocai.powers;

import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.DamageAction;
import com.megacrit.cardcrawl.actions.common.RemoveSpecificPowerAction;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import wocai.cards.Diversion;

import java.util.ArrayList;

public class DiversionPower extends DuelPower {
    public DiversionPower(AbstractPlayer player) {
        super(Diversion.ID, player, -1, "thorns", PowerType.BUFF);
        isTurnBased = true;
    }

    public static void redirect(AbstractCreature player, AbstractCreature source, int absorbed) {
        if (absorbed <= 0 || !player.hasPower(Diversion.ID)) return;
        ArrayList<AbstractMonster> others = new ArrayList<>();
        for (AbstractMonster enemy : AbstractDungeon.getMonsters().monsters)
            if (enemy != source && !enemy.isDeadOrEscaped() && !enemy.halfDead) others.add(enemy);
        if (others.isEmpty()) return;
        AbstractMonster victim = others.get(others.size() == 1 ? 0 : AbstractDungeon.cardRandomRng.random(others.size() - 1));
        player.getPower(Diversion.ID).flash();
        AbstractDungeon.actionManager.addToTop(new DamageAction(victim,
                new DamageInfo(player, absorbed, DamageInfo.DamageType.THORNS),
                AbstractGameAction.AttackEffect.BLUNT_LIGHT));
    }

    @Override public void atStartOfTurn() {
        addToTop(new RemoveSpecificPowerAction(owner, owner, this));
    }
}
