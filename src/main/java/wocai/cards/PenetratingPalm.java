package wocai.cards;

import com.evacipated.cardcrawl.mod.stslib.damagemods.AbstractDamageModifier;
import com.evacipated.cardcrawl.mod.stslib.damagemods.BindingHelper;
import com.megacrit.cardcrawl.actions.AbstractGameAction.AttackEffect;
import com.megacrit.cardcrawl.actions.common.DamageAction;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

import java.util.Collections;

public class PenetratingPalm extends FaJinAttack {
    private int secondHit;

    public PenetratingPalm() {
        super("wocai:PenetratingPalm", CardRarity.RARE, false, 2, 12, 10);
    }

    @Override protected int extraDamage(AbstractMonster target) { return 0; }

    @Override public void applyPowers() { preview(null); }

    @Override public void calculateCardDamage(AbstractMonster target) { preview(target); }

    private void preview(AbstractMonster target) {
        int points = super.extraDamage(target);
        int first = baseDamage;
        secondHit = 0;
        // Calculate each hit independently, leaving !D! on the first hit.
        if (points > 0) {
            try {
                baseDamage = 2 * points;
                super.calculateCardDamage(target);
                secondHit = damage;
            } finally {
                baseDamage = first;
            }
        }
        super.calculateCardDamage(target);
        CardStrings text = CardCrawlGame.languagePack.getCardStrings(cardID);
        show(points == 0 ? text.DESCRIPTION : String.format(text.EXTENDED_DESCRIPTION[0], secondHit));
    }

    private void show(String description) {
        if (!description.equals(rawDescription)) {
            rawDescription = description;
            initializeDescription();
        }
    }

    @Override public void resetAttributes() {
        super.resetAttributes();
        show(CardCrawlGame.languagePack.getCardStrings(cardID).DESCRIPTION);
    }

    @Override protected void deal(AbstractPlayer player, AbstractMonster target) {
        super.deal(player, target);
        if (!spentOnLastUse) return;
        // Only this DamageInfo bypasses Block. Keep ordinary attack hooks and damage caps.
        DamageInfo info = BindingHelper.makeInfo(Collections.singletonList(new PierceBlock()),
                player, secondHit, damageTypeForTurn);
        addToBot(new DamageAction(target, info, AttackEffect.BLUNT_HEAVY));
    }

    private static class PierceBlock extends AbstractDamageModifier {
        @Override public boolean ignoresBlock(AbstractCreature target) { return true; }
        @Override public AbstractDamageModifier makeCopy() { return new PierceBlock(); }
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeDamage(4);
        upgradeMagicNumber(4);
    }
}
