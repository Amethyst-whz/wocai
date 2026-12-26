package wocai.powers;

import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.AbstractGameAction.AttackEffect;
import com.megacrit.cardcrawl.actions.common.*;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.CardGroup;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.helpers.CardLibrary;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.AbstractPower;
import com.megacrit.cardcrawl.powers.DrawCardNextTurnPower;
import wocai.cards.CharacterCard;
import wocai.cards.DuelCard;
import wocai.powers.AmyOrders.Kind;
import wocai.powers.AmyOrders.Order;

import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/** A turn-local ledger. Completed orders leave a marker for Break In until turn end. */
public class CalmAmyPower extends AbstractPower {
    public static final String POWER_ID = "wocai:CalmAmy";
    private final AmyOrders orders = new AmyOrders();
    private boolean discount;

    // GameActionManager is re-used. Reset the ledger when the player prepares a new combat.
    private static AmyOrders.Tips tips = new AmyOrders.Tips();

    @com.evacipated.cardcrawl.modthespire.lib.SpirePatch(clz = AbstractPlayer.class, method = "preBattlePrep")
    public static class ResetTips {
        public static void Prefix(AbstractPlayer __instance) { tips = new AmyOrders.Tips(); }
    }

    public static int activateTips() { return tips.activate(); }

    private CalmAmyPower(AbstractPlayer player) {
        owner = player;
        ID = POWER_ID;
        name = CardCrawlGame.languagePack.getPowerStrings(ID).NAME;
        type = PowerType.BUFF;
        isTurnBased = true;
        loadRegion("entangle");
    }

    private static CalmAmyPower current(AbstractPlayer player) {
        return player == null ? null : (CalmAmyPower) player.getPower(POWER_ID);
    }

    public static boolean discounted(AbstractPlayer player) {
        CalmAmyPower power = current(player);
        return power != null && power.discount;
    }

    public static AbstractGameAction issue(AbstractPlayer player, Kind kind, int reward) {
        return new AbstractGameAction() {
            @Override public void update() {
                isDone = true;
                CalmAmyPower power = current(player);
                boolean create = power == null;
                if (create) power = new CalmAmyPower(player);
                power.orders.issue(kind, reward);
                power.updateDescription();
                if (create) addToTop(new ApplyPowerAction(player, player, power, 1));
                else power.flash();
            }
        };
    }

    @Override public void onPlayCard(AbstractCard card, AbstractMonster target) {
        boolean attack = card.type == AbstractCard.CardType.ATTACK;
        AbstractCard.CardTags tag = card instanceof CharacterCard ? ((CharacterCard) card).character : null;
        reward(orders.play(attack, card.type == AbstractCard.CardType.SKILL,
                DuelCard.isYeLin(card), tag == null ? null : tag.name()));
    }

    @Override public void onAttack(DamageInfo info, int damage, AbstractCreature target) {
        // Count the resolving attack, including autoplay and fully blocked hits.
        AbstractCard card = ((AbstractPlayer) owner).cardInUse;
        if (card == null || card.type != AbstractCard.CardType.ATTACK
                || info.owner != owner || info.type != DamageInfo.DamageType.NORMAL
                || !(target instanceof AbstractMonster) || target.isDeadOrEscaped() || target.halfDead) return;
        reward(orders.hit());
    }

    private void reward(List<Order> done) {
        updateDescription();
        if (done.isEmpty()) return;
        flash();
        AbstractPlayer player = (AbstractPlayer) owner;
        // Resolve after the action manager has charged the card that completed the order.
        if (!discount && orders.completed()) addToBot(new AbstractGameAction() {
            @Override public void update() {
                discount = true;
                player.hand.applyPowers();
                isDone = true;
            }
        });
        for (Order order : done) {
            int n = order.reward;
            int bonus = tips.complete(order.kind);
            if (bonus > 0) addToBot(new GainGoldAction(bonus));
            switch (order.kind) {
                case EXPOSE:
                    DuelCard.weakenAndExposeAll(player, 0, n);
                    break;
                case ATTACKS:
                    addToBot(new DamageAllEnemiesAction(player, DamageInfo.createDamageMatrix(n, true),
                            DamageInfo.DamageType.THORNS, AttackEffect.BLUNT_HEAVY));
                    break;
                case HITS:
                    addToBot(new ApplyPowerAction(player, player, new FireSupportPower(player, n), n));
                    break;
                case COMMISSION:
                case YELIN: addToBot(new GainBlockAction(player, player, n)); break;
                case EXTRACT: addToBot(wocai.cards.SafeExtraction.reward(n)); break;
                case MIX: addToBot(new GainEnergyAction(n)); break;
                case TEAM:
                    addToBot(new ApplyPowerAction(player, player, new DrawCardNextTurnPower(player, n), n));
                    break;
            }
            AbstractPower guard = player.getPower(OnlyBodyguardPower.POWER_ID);
            if (guard != null) {
                guard.flash();
                addToBot(new GainBlockAction(player, player, guard.amount));
            }
        }
    }

    @Override public void atEndOfTurn(boolean isPlayer) {
        if (!isPlayer) return;
        orders.finish();
        discount = false;
        addToBot(new RemoveSpecificPowerAction(owner, owner, this));
    }

    private static String[] text() {
        return CardCrawlGame.languagePack.getPowerStrings(POWER_ID).DESCRIPTIONS;
    }

    private static String describe(Order o) {
        String[] t = text();
        switch (o.kind) {
            case ATTACKS: return String.format(t[0], o.progress(), o.reward);
            case HITS:   return String.format(t[1], o.progress(), o.reward);
            case COMMISSION: return String.format(t[2], o.reward);
            case YELIN:  return String.format(t[3], o.reward);
            case MIX:    return t[4 + o.progress()];
            case TEAM:   return String.format(t[7], o.progress());
            case EXTRACT: return String.format(t[10], o.progress(), o.reward);
            case EXPOSE: return String.format(t[11], o.progress(), o.reward);
            default: throw new AssertionError(o.kind);
        }
    }

    @Override public void updateDescription() {
        amount = orders.pending().isEmpty() ? -1 : orders.pending().size();
        StringBuilder out = new StringBuilder();
        if (orders.completed()) out.append(text()[8]);
        for (Order order : orders.pending()) {
            if (out.length() > 0) out.append(" NL ");
            out.append(describe(order));
        }
        description = out.toString();
    }

    /** Winnie resolves her normal skill progress before choosing among the remaining orders. */
    public static AbstractGameAction assist(AbstractPlayer player) {
        return new AbstractGameAction() {
            private final Map<AbstractCard, Order> options = new IdentityHashMap<>();
            @Override public void update() {
                CalmAmyPower power = current(player);
                if (power == null || power.orders.pending().isEmpty()) {
                    isDone = true;
                    return;
                }
                if (options.isEmpty()) {
                    if (power.orders.pending().size() == 1) {
                        power.reward(power.orders.assist(power.orders.pending().get(0)));
                        isDone = true;
                        return;
                    }
                    CardGroup group = new CardGroup(CardGroup.CardGroupType.UNSPECIFIED);
                    for (Order o : power.orders.pending()) {
                        AbstractCard preview = CardLibrary.getCopy(o.kind.card);
                        preview.rawDescription = describe(o);
                        preview.initializeDescription();
                        group.addToBottom(preview);
                        options.put(preview, o);
                    }
                    AbstractDungeon.gridSelectScreen.open(group, 1, text()[9], false);
                    return;
                }
                if (AbstractDungeon.isScreenUp) return;
                if (!AbstractDungeon.gridSelectScreen.selectedCards.isEmpty()) {
                    AbstractCard chosen = AbstractDungeon.gridSelectScreen.selectedCards.get(0);
                    AbstractDungeon.gridSelectScreen.selectedCards.clear();
                    power.reward(power.orders.assist(options.get(chosen)));
                }
                isDone = true;
            }
        };
    }
}
