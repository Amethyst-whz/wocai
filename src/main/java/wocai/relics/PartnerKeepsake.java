package wocai.relics;

import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.vfx.cardManip.ShowCardAndObtainEffect;
import wocai.cards.YeLinRewards;

abstract class PartnerKeepsake extends YeLinRelic {
    private final AbstractCard.CardTags partner;

    PartnerKeepsake(String id, AbstractCard.CardTags partner) {
        super(id, RelicTier.UNCOMMON, LandingSound.MAGICAL);
        this.partner = partner;
    }

    @Override public void onEquip() {
        float x = Settings.WIDTH * 0.38f;
        for (AbstractCard card : YeLinRewards.upgradedPair(partner)) {
            AbstractDungeon.effectList.add(new ShowCardAndObtainEffect(card, x, Settings.HEIGHT * 0.5f));
            x += Settings.WIDTH * 0.24f;
        }
    }
}
