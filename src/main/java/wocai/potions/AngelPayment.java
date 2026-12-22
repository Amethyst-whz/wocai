package wocai.potions;

import com.evacipated.cardcrawl.modthespire.lib.SpireField;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireReturn;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.potions.AbstractPotion;
import com.megacrit.cardcrawl.potions.FairyPotion;
import com.megacrit.cardcrawl.powers.AbstractPower;
import com.megacrit.cardcrawl.relics.AbstractRelic;
import com.megacrit.cardcrawl.relics.LizardTail;
import com.megacrit.cardcrawl.relics.MarkOfTheBloom;
import com.megacrit.cardcrawl.rooms.AbstractRoom;
import com.megacrit.cardcrawl.screens.DeathScreen;
import wocai.block.HuaJinBlock;
import wocai.powers.BerserkerModePower;

public final class AngelPayment {
    // Victory and escape can discard the action queue and combat powers. Keep the obligation on the room.
    @SpirePatch(clz = AbstractRoom.class, method = SpirePatch.CLASS)
    public static class Fields {
        public static SpireField<AngelRules.Obligation> bill = new SpireField<>(AngelRules.Obligation::new);
    }

    static boolean pending() {
        return Fields.bill.get(AbstractDungeon.getCurrRoom()).pending();
    }

    static boolean begin() {
        return Fields.bill.get(AbstractDungeon.getCurrRoom()).begin();
    }

    private static boolean settle(AbstractRoom room) {
        return Fields.bill.get(room).settle(AngelPayment::pay);
    }

    private static boolean pay() {
        AbstractPlayer p = AbstractDungeon.player;
        if (p == null || p.isDead) return false;
        AbstractPower power = p.getPower(BerserkerModePower.TRUE_ID);
        if (power != null) {
            p.powers.remove(power);
            power.onRemove();
            if (BerserkerModePower.uncontrolled(p)) HuaJinBlock.stopDeflecting(p);
            AbstractDungeon.onModifyPower();
        }
        AngelRules.Price<AbstractCard> price = BlackAngel.price(p);
        if (!price.complete()) return deathOrRevive(p);
        for (AbstractCard card : price.payment()) p.masterDeck.removeCard(card);
        return true;
    }

    // Direct death bypasses Block, Buffer, Intangible and on-damage triggers. Vanilla rescue order.
    private static boolean deathOrRevive(AbstractPlayer p) {
        p.currentHealth = 0;
        p.healthBarUpdatedEvent();
        if (!p.hasRelic(MarkOfTheBloom.ID)) {
            for (AbstractPotion potion : p.potions) {
                if (FairyPotion.POTION_ID.equals(potion.ID)) {
                    potion.flash();
                    potion.use(p);
                    AbstractDungeon.topPanel.destroyPotion(potion.slot);
                    return true;
                }
            }
            AbstractRelic tail = p.getRelic(LizardTail.ID);
            if (tail != null && tail.counter == -1) {
                tail.onTrigger();
                return true;
            }
        }
        p.isDead = true;
        if (p.currentBlock > 0) p.loseBlock();
        AbstractDungeon.deathScreen = new DeathScreen(AbstractDungeon.getMonsters());
        return false;
    }

    @SpirePatch(clz = AbstractRoom.class, method = "endTurn")
    public static class Turn {
        public static SpireReturn<Void> Prefix(AbstractRoom room) {
            if (settle(room)) return SpireReturn.Continue();
            AbstractDungeon.player.isEndingTurn = false;
            return SpireReturn.Return(null);
        }
    }

    @SpirePatch(clz = AbstractRoom.class, method = "endBattle")
    public static class Battle {
        public static SpireReturn<Void> Prefix(AbstractRoom room) {
            return settle(room) ? SpireReturn.Continue() : SpireReturn.Return(null);
        }
    }
}
