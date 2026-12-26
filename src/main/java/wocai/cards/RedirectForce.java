package wocai.cards;

import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import wocai.enums.YeLinEnums;
import wocai.powers.BerserkerModePower;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

public class RedirectForce extends DeflectionCard {
    public static final String ID = "wocai:RedirectForce";

    public RedirectForce() {
        super(ID, CardType.SKILL, CardRarity.COMMON, CardTarget.SELF, 2, false);
        baseBlock = block = 14;
    }

    @Override public void use(AbstractPlayer player, AbstractMonster target) {
        deflect(player, false);
        if (BerserkerModePower.uncontrolled(player)) return;
        addToBot(new AbstractGameAction() {
            @Override public void update() {
                isDone = true;
                // Read from the top without shuffling or consuming another random roll.
                java.util.List<AbstractCard> pile = player.drawPile.group;
                for (int i = pile.size() - 1; i >= 0; --i) {
                    AbstractCard card = pile.get(i);
                    if (!card.hasTag(YeLinEnums.FA_JIN)) continue;
                    if (i < pile.size() - 1) player.drawPile.addToTop(pile.remove(i));
                    break;
                }
            }
        });
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeBlock(4);
    }
}
