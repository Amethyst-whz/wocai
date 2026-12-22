package wocai.potions;

import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.helpers.PowerTip;
import wocai.enums.YeLinEnums;
import wocai.powers.BerserkerModePower;
import wocai.powers.BerserkerRules;
import static wocai.potions.AngelRules.Partner;

public class BlackAngel extends BasePotion {
    public static final String ID = "wocai:BlackAngel";
    private String lastPreview;

    public BlackAngel() {
        super(ID, AngelRules.ENERGY, PotionRarity.RARE, PotionSize.MOON, new com.badlogic.gdx.graphics.Color(0.19f, 0.10f, 0.26f, 1f), null, null);
    }

    @Override public int getPrice() { return AngelRules.PRICE; }

    // A fixed transformation, not a scalable Strength effect.
    @Override public int getPotency() { return AngelRules.ENERGY; }

    static AngelRules.Price<AbstractCard> price(AbstractPlayer p) {
        AngelRules.Price<AbstractCard> price = new AngelRules.Price<>();
        if (p == null || p.masterDeck == null) return price;
        for (AbstractCard c : p.masterDeck.group) {
            Partner partner = c.hasTag(YeLinEnums.XIAO_QIN) ? Partner.QIN :
                    c.hasTag(YeLinEnums.SHU_SHA) ? Partner.SHA :
                    c.hasTag(YeLinEnums.AMY) ? Partner.AMY : null;
            price.consider(partner, c, c.rarity == AbstractCard.CardRarity.RARE, c.upgraded,
                    c.inBottleFlame || c.inBottleLightning || c.inBottleTornado);
        }
        return price;
    }

    @Override public String getDescription() {
        return DESCRIPTIONS[0];
    }

    private void refresh() {
        AngelRules.Price<AbstractCard> cost = price(AbstractDungeon.player);
        StringBuilder s = new StringBuilder();
        for (Partner who : Partner.values()) {
            int count = cost.count(who);
            s.append(count > 0 ? "#g" : "#r").append(DESCRIPTIONS[1 + who.ordinal()]).append(count).append(" ");
        }
        if (cost.complete()) {
            s.append("NL ").append(DESCRIPTIONS[4]);
            for (AbstractCard card : cost.payment()) s.append(" ").append(card.name);
        } else s.append("NL ").append(DESCRIPTIONS[5]);
        String preview = s.toString();
        if (!preview.equals(lastPreview) || tips.size() < 2) {
            lastPreview = preview;
            tips.clear();
            tips.add(new PowerTip(name, description));
            tips.add(new PowerTip(DESCRIPTIONS[6], preview));
        }
    }

    @Override public void addAdditionalTips() { refresh(); }

    @Override public void update() {
        super.update();
        if (hb.hovered) refresh();
    }

    @Override public boolean canUse() {
        return super.canUse() && !AngelPayment.pending();
    }

    @Override public void use(AbstractCreature target) {
        if (!AngelPayment.begin()) return;
        AbstractPlayer p = AbstractDungeon.player;
        p.addPower(new BerserkerModePower(p, BerserkerRules.Mode.TRUE));
        p.gainEnergy(AngelRules.ENERGY);
        AbstractDungeon.onModifyPower();
    }
}
