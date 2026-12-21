package wocai.cards;

import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.DexterityPower;
import com.megacrit.cardcrawl.powers.StrengthPower;

public class LoneWolf extends DuelCard {
    public static final String ID = "wocai:LoneWolf";
    private int preview = -1;

    public LoneWolf() {
        super(ID, CardType.POWER, CardRarity.RARE, CardTarget.SELF, 3, false);
    }

    @Override public void applyPowers() {
        super.applyPowers();
        AbstractPlayer player = AbstractDungeon.player;
        if (player == null || player.masterDeck == null) return;
        int partners = countPartners(player.masterDeck.group);
        if (preview == partners) return;
        preview = partners;
        String template = CardCrawlGame.languagePack.getCardStrings(ID).EXTENDED_DESCRIPTION[0];
        rawDescription = String.format(template, partnerSlots() - partners, partners, partners);
        initializeDescription();
    }

    @Override public void use(AbstractPlayer player, AbstractMonster target) {
        int dexterity = countPartners(player.masterDeck.group);
        int strength = partnerSlots() - dexterity;
        if (strength > 0)
            addToBot(new ApplyPowerAction(player, player, new StrengthPower(player, strength), strength));
        if (dexterity > 0)
            addToBot(new ApplyPowerAction(player, player, new DexterityPower(player, dexterity), dexterity));
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeBaseCost(2);
    }
}
