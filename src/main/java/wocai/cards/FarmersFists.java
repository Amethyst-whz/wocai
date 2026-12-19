package wocai.cards;

import com.megacrit.cardcrawl.actions.common.DrawCardAction;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import wocai.block.HuaJinCounter;

public class FarmersFists extends FaJinAttack {
    public static final String ID = "wocai:FarmersFists";

    public FarmersFists() {
        super(ID, CardRarity.UNCOMMON, false, 2, 5, 9);
    }

    private final int[] hits = new int[3];
    private int punch;

    @Override protected int extraDamage(AbstractMonster target) {
        return HuaJinCounter.punchBonus(super.extraDamage(target), punch);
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
        CardStrings text = CardCrawlGame.languagePack.getCardStrings(ID);
        show(hits[0] == hits[2] ? text.DESCRIPTION
                : String.format(text.EXTENDED_DESCRIPTION[0], hits[1], hits[2]));
    }

    private void show(String description) {
        if (!description.equals(rawDescription)) {
            rawDescription = description;
            initializeDescription();
        }
    }

    @Override public void resetAttributes() {
        super.resetAttributes();
        show(CardCrawlGame.languagePack.getCardStrings(ID).DESCRIPTION);
    }

    @Override protected void deal(AbstractPlayer player, AbstractMonster target) {
        for (int value : hits) hit(player, target, value);
    }

    @Override protected void afterRelease(AbstractPlayer player, int paid) {
        int draw = HuaJinCounter.punchDraw(paid);
        if (draw > 0) addToBot(new DrawCardAction(player, draw));
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeDamage(1);
        upgradeMagicNumber(3);
    }
}
