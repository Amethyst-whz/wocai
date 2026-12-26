package wocai.cards;

/** Keep the original starter ID so saves and local artwork continue to resolve. */
public class OpeningStrike extends FaJinAttack {
    public static final String ID = "wocai:OpeningStrike";

    public OpeningStrike() {
        super(ID, CardRarity.BASIC, false, 1, 6, 6);
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeDamage(3);
        upgradeMagicNumber(3);
    }
}
