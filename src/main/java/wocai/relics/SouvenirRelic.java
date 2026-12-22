package wocai.relics;

import com.megacrit.cardcrawl.helpers.PowerTip;

abstract class SouvenirRelic extends YeLinRelic {
    SouvenirRelic(String id, RelicTier tier, LandingSound sound, int icon) {
        super(id, tier, sound);
        icon(icon);
    }

    final void icon(int icon) {
        img = outlineImg = SouvenirArt.texture(icon, 128);
        largeImg = SouvenirArt.texture(icon, 256);
    }

    final void refreshText() {
        description = getUpdatedDescription();
        tips.clear();
        tips.add(new PowerTip(name, description));
        initializeTips();
    }
}
