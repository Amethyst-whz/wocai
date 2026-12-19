package wocai.powers;

import basemod.cardmods.EtherealMod;
import basemod.cardmods.ExhaustMod;
import basemod.helpers.CardModifierManager;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.MakeTempCardInHandAction;
import com.megacrit.cardcrawl.actions.common.RemoveSpecificPowerAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.powers.AbstractPower;

import java.util.ArrayList;
import java.util.List;

/** Keep separate snapshots if more than one skill was copied this turn. */
public class HomeworkPower extends DuelPower {
    public static final String POWER_ID = "wocai:CopyHomework";
    private final List<AbstractCard> copies = new ArrayList<>();

    private HomeworkPower(AbstractPlayer player, AbstractCard copy) {
        super(POWER_ID, player, 1, "draw", PowerType.BUFF);
        copies.add(copy);
    }

    public static void remember(AbstractPlayer player, AbstractCard original) {
        AbstractCard copy = original.makeStatEquivalentCopy();
        copy.resetAttributes();
        if (!copy.isEthereal) CardModifierManager.addModifier(copy, new EtherealMod());
        if (!copy.exhaust) CardModifierManager.addModifier(copy, new ExhaustMod());
        AbstractPower existing = player.getPower(POWER_ID);
        if (existing instanceof HomeworkPower) {
            ((HomeworkPower) existing).copies.add(copy);
            existing.stackPower(1);
            existing.updateDescription();
        } else {
            AbstractDungeon.actionManager.addToTop(
                    new ApplyPowerAction(player, player, new HomeworkPower(player, copy), 1));
        }
    }

    @Override public void atStartOfTurn() {
        flash();
        for (AbstractCard copy : copies) addToBot(new MakeTempCardInHandAction(copy, 1));
        addToBot(new RemoveSpecificPowerAction(owner, owner, this));
    }
}
