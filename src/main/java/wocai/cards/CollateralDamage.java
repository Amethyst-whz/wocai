package wocai.cards;

public class CollateralDamage extends FaJinAttack {
    public CollateralDamage() {
        super("wocai:CollateralDamage", CardRarity.UNCOMMON, true, 0, 3, 6);
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeDamage(2);
        upgradeMagicNumber(3);
    }
}
