package wocai.cards;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.helpers.FontHelper;
import com.megacrit.cardcrawl.screens.SingleCardViewPopup;
import wocai.util.TextureLoader;

/** Mirror the energy corner on the card and in the enlarged preview. */
public final class FaJinBadge {
    @SpirePatch(clz = AbstractCard.class, method = "renderEnergy")
    public static class Card {
        public static void Postfix(AbstractCard card, SpriteBatch sb, boolean ___darken) {
            if (card instanceof FaJinAttack && !___darken && !card.isFlipped)
                draw((FaJinAttack) card, sb, card.current_x, card.current_y, card.drawScale, card.angle, card.transparency);
        }
    }

    @SpirePatch(clz = SingleCardViewPopup.class, method = "renderCost")
    public static class Popup {
        public static void Postfix(SingleCardViewPopup popup, SpriteBatch sb, AbstractCard ___card) {
            if (___card instanceof FaJinAttack)
                draw((FaJinAttack) ___card, sb, Settings.WIDTH / 2f, Settings.HEIGHT / 2f, 2f, 0f, 1f);
        }
    }

    private static void draw(FaJinAttack card, SpriteBatch sb, float cx, float cy, float scale, float angle, float alpha) {
        if (card.isLocked || !card.isSeen || alpha <= 0) return;
        float unit = scale * Settings.scale;
        float cos = MathUtils.cosDeg(angle), sin = MathUtils.sinDeg(angle);
        float x = cx + unit * (128 * cos - 188 * sin);
        float y = cy + unit * (128 * sin + 188 * cos);
        Texture icon = TextureLoader.getTexture("wocai/images/powers/large/fajin.png");
        Color saved = sb.getColor().cpy();
        sb.setColor(1, 1, 1, alpha);
        sb.draw(icon, x - 32, y - 32, 32, 32, 64, 64, unit, unit, angle + 150, 0, 0, 128, 128, false, false);
        sb.setColor(saved);
        FontHelper.renderFontCentered(sb, FontHelper.cardEnergyFont_L, Integer.toString(card.jinLimit),
                x + 12 * unit * (cos + sin), y + 12 * unit * (sin - cos),
                new Color(1f, 0.94f, 0.73f, alpha), 0.72f * scale);
    }
}
