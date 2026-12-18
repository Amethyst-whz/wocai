package wocai.credit;

import basemod.abstracts.CustomSavable;
import com.evacipated.cardcrawl.modthespire.lib.SpireField;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import wocai.relics.BlackGoldCard;

/** Keep the bill on the player even if an event trades away the relic. */
public class CreditSave implements CustomSavable<CreditAccount> {
    @SpirePatch(clz = AbstractPlayer.class, method = SpirePatch.CLASS)
    public static class Fields {
        public static SpireField<CreditAccount> account = new SpireField<>(() -> null);
    }

    public static CreditAccount current() {
        AbstractPlayer player = AbstractDungeon.player;
        return player == null ? null : Fields.account.get(player);
    }

    public static void open() {
        if (current() == null) Fields.account.set(AbstractDungeon.player, new CreditAccount());
        collect(AbstractDungeon.player);
    }

    public static void collect(AbstractPlayer player) {
        CreditAccount account = current();
        if (player != AbstractDungeon.player || account == null) return;
        player.gold = account.repay(player.gold);
        BlackGoldCard.refresh(player, account);
    }

    public static void close() {
        Fields.account.set(AbstractDungeon.player, null);
        BlackGoldCard.refresh(AbstractDungeon.player, null);
    }

    @Override public CreditAccount onSave() {
        return current();
    }

    @Override public void onLoad(CreditAccount data) {
        if (AbstractDungeon.player == null) return;
        Fields.account.set(AbstractDungeon.player, data);
        if (data != null) collect(AbstractDungeon.player);
    }
}
