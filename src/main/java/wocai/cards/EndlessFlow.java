package wocai.cards;

import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import wocai.block.HuaJinBlock;

public class EndlessFlow extends DeflectionCard {
    public static final String ID = "wocai:EndlessFlow";

    public EndlessFlow() {
        super(ID, CardType.SKILL, CardRarity.UNCOMMON, CardTarget.SELF, 1, false);
        baseBlock = block = 5;
        exhaust = true;
    }

    @Override public void use(AbstractPlayer player, AbstractMonster target) {
        deflect(player, false);
        // The first action must resolve before we read the actual remaining marked block.
        addToBot(new AbstractGameAction() {
            @Override public void update() {
                int marked = HuaJinBlock.remaining(player);
                if (marked > 0) addToTop(new HuaJinBlock(player, marked, false));
                isDone = true;
            }
        });
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeBlock(3);
    }
}
