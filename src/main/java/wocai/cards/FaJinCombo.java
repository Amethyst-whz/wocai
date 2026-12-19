package wocai.cards;

import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import wocai.block.HuaJinCounter;

import java.util.Arrays;

/** One payment per combo. Each hit gets its own modifiers and damage preview. */
abstract class FaJinCombo extends FaJinAttack {
    private final int[] hits;
    private int punch;

    protected FaJinCombo(String id, int cost, int base, int points, int count) {
        super(id, CardRarity.UNCOMMON, false, cost, base, points);
        hits = new int[count];
    }

    protected int comboBonus(AbstractMonster target) {
        return super.extraDamage(target);
    }

    @Override protected int extraDamage(AbstractMonster target) {
        return HuaJinCounter.punchBonus(comboBonus(target), punch, hits.length);
    }

    @Override public void applyPowers() { calculateCombo(null); }

    @Override public void calculateCardDamage(AbstractMonster target) { calculateCombo(target); }

    private void calculateCombo(AbstractMonster target) {
        // Finish on the first hit so !D! and the normal damage preview agree.
        for (int i = hits.length - 1; i >= 0; i--) {
            punch = i;
            if (target == null) super.applyPowers();
            else super.calculateCardDamage(target);
            hits[i] = damage;
        }
        CardStrings text = CardCrawlGame.languagePack.getCardStrings(cardID);
        if (hits[0] == hits[hits.length - 1]) show(text.DESCRIPTION);
        else show(String.format(text.EXTENDED_DESCRIPTION[0],
                Arrays.stream(hits, 1, hits.length).boxed().toArray()));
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
        for (int value : hits) hit(player, target, value);
    }
}
