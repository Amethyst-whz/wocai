package wocai.powers;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureAtlas.AtlasRegion;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.math.Vector3;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.powers.AbstractPower;
import wocai.util.TextureLoader;

abstract class TaijiPower extends AbstractPower {
    private final Matrix4 original = new Matrix4();
    private final Matrix4 aligned = new Matrix4();
    private float rotation;

    protected void loadTaiji(String icon, float rotation) {
        String path = "wocai/images/powers/";
        region48 = new AtlasRegion(TextureLoader.getTexture(path + icon + ".png"), 0, 0, 48, 48);
        region128 = new AtlasRegion(TextureLoader.getTexture(path + "large/" + icon + ".png"), 0, 0, 128, 128);
        this.rotation = rotation;
    }

    @Override public void renderIcons(SpriteBatch sb, float x, float y, Color tint) {
        if (amount <= 0) return;
        // Both source icons have diagonal axes. Put the dark dot above the light one.
        // The game draws the numeric badge separately in the original coordinates.
        original.set(sb.getTransformMatrix());
        // The painted circle is centred at (24.6, 24.6) in each 48 px texture.
        float offset = 0.6f * Settings.scale * (Settings.isMobile ? 1.17f : 1f);
        aligned.set(original).translate(x, y, 0).rotate(Vector3.Z, rotation)
                .translate(-x - offset, -y + offset, 0);
        sb.setTransformMatrix(aligned);
        try {
            super.renderIcons(sb, x, y, tint);
        } finally {
            sb.setTransformMatrix(original);
        }
    }
}
