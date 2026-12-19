package wocai.powers;

import com.megacrit.cardcrawl.actions.AbstractGameAction.AttackEffect;
import com.megacrit.cardcrawl.actions.common.DamageRandomEnemyAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import wocai.block.HuaJinBlock;

public class SideBySidePower extends DuelPower {
    public static final String POWER_ID = "wocai:SideBySide";

    public SideBySidePower(AbstractPlayer player) {
        super(POWER_ID, player, 1, "armor", PowerType.BUFF);
    }

    @Override public void updateDescription() {
        String[] parts = CardCrawlGame.languagePack.getPowerStrings(ID).DESCRIPTIONS;
        description = parts[0] + (2 * amount) + parts[1] + (3 * amount) + parts[2];
    }

    @Override public void onPlayCard(AbstractCard card, AbstractMonster target) {
        // Listen to cards only. Multi-hit attacks and block from powers never retrigger this.
        if (card.type == AbstractCard.CardType.ATTACK) {
            flash();
            addToBot(new HuaJinBlock((AbstractPlayer) owner, 2 * amount, false));
        } else if (card.type == AbstractCard.CardType.SKILL && card.baseBlock > 0) {
            flash();
            DamageInfo counter = new DamageInfo(owner, 3 * amount, DamageInfo.DamageType.THORNS);
            addToBot(new DamageRandomEnemyAction(counter, AttackEffect.BLUNT_LIGHT));
        }
    }
}
