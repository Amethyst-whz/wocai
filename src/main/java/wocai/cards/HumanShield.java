package wocai.cards;

import com.evacipated.cardcrawl.modthespire.lib.SpireField;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.monsters.MonsterGroup;
import wocai.powers.BerserkerModePower;
import wocai.powers.BerserkerRules;

public class HumanShield extends DuelCard {
    public HumanShield() {
        super("wocai:HumanShield", CardType.SKILL, CardRarity.COMMON, CardTarget.SELF, 1, false);
        baseBlock = block = 7;
    }

    // All copies share the most recent death, even if the card is drawn later.
    @SpirePatch(clz = MonsterGroup.class, method = SpirePatch.CLASS)
    public static class Battle {
        public static final SpireField<Integer> lastMaxHp = new SpireField<>(() -> 0);
    }

    @SpirePatch(clz = AbstractMonster.class, method = "die", paramtypez = {boolean.class})
    public static class LastKill {
        public static void Prefix(AbstractMonster monster, boolean triggerRelics) {
            if (!triggerRelics || monster.isDying || monster.isEscaping || monster.halfDead
                    || monster.currentHealth > 0 || AbstractDungeon.currMapNode == null) return;
            MonsterGroup group = AbstractDungeon.getMonsters();
            if (group != null && group.monsters.contains(monster))
                Battle.lastMaxHp.set(group, monster.maxHealth);
        }
    }

    @Override protected void applyPowersToBlock() {
        int normal = baseBlock;
        int level = BerserkerModePower.level(AbstractDungeon.player);
        if (level > 0 && AbstractDungeon.currMapNode != null) {
            MonsterGroup group = AbstractDungeon.getMonsters();
            if (group != null) baseBlock += BerserkerRules.shieldBonus(level, Battle.lastMaxHp.get(group));
        }
        try {
            super.applyPowersToBlock();
        } finally {
            baseBlock = normal;
        }
        isBlockModified = block != normal;
    }

    @Override public void use(AbstractPlayer player, AbstractMonster target) {
        applyPowersToBlock();
        guard(player);
    }

    @Override public void upgrade() {
        if (upgraded) return;
        upgradeName();
        upgradeBlock(3);
    }
}
