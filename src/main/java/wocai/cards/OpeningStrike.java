package wocai.cards;

import basemod.abstracts.AbstractCardModifier;
import basemod.abstracts.CustomCard;
import basemod.helpers.CardModifierManager;
import com.megacrit.cardcrawl.actions.common.DamageAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.WeakPower;
import wocai.powers.BerserkerModePower;
import wocai.powers.BerserkerRules;

import static com.megacrit.cardcrawl.actions.AbstractGameAction.AttackEffect.BLUNT_HEAVY;

public class OpeningStrike extends CustomCard {
    public static final String ID = "wocai:OpeningStrike";
    private static final CardStrings TEXT = CardCrawlGame.languagePack.getCardStrings(ID);

    public OpeningStrike() {
        super(ID, TEXT.NAME, "wocai/images/cards/attack/default.png", 1, TEXT.DESCRIPTION,
                CardType.ATTACK, CardColor.RED, CardRarity.BASIC, CardTarget.ENEMY);
        baseDamage = damage = 6;
        CardModifierManager.addModifier(this, new NextLevel());
    }

    // Preview and use share the vanilla damage pipeline. Never mutate powers to preview a card.
    public static class NextLevel extends AbstractCardModifier {
        @Override public boolean isInherent(AbstractCard card) { return true; }
        @Override public AbstractCardModifier makeCopy() { return new NextLevel(); }

        @Override public float modifyDamageFinal(float damage, DamageInfo.DamageType type,
                                                AbstractCard card, AbstractMonster target) {
            AbstractPlayer player = AbstractDungeon.player;
            if (player == null || type != DamageInfo.DamageType.NORMAL) return damage;
            return BerserkerRules.openingDamage(damage, BerserkerModePower.level(player),
                    player.hasPower(WeakPower.POWER_ID));
        }
    }

    @Override public void use(AbstractPlayer player, AbstractMonster target) {
        addToBot(BerserkerMode.gain(player));
        addToBot(new DamageAction(target, new DamageInfo(player, damage, damageTypeForTurn), BLUNT_HEAVY));
    }

    @Override public void upgrade() {
        if (!upgraded) {
            upgradeName();
            upgradeDamage(3);
        }
    }
}
