package wocai.cards;

public class DelayedCounter extends FaJinAttack {
    public static final String ID = "wocai:DelayedCounter";

    public DelayedCounter() {
        super(ID, CardRarity.COMMON, false, 1, 6, 8, 8);
        selfRetain = true;
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeDamage(3);
    }
}
