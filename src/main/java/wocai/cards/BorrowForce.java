package wocai.cards;

public class BorrowForce extends FaJinAttack {
    public BorrowForce() {
        super("wocai:BorrowForce", CardRarity.COMMON, false, 1, 8, 6, 6);
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeDamage(3);
    }
}
