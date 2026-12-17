package wocai.powers;

import com.badlogic.gdx.graphics.g2d.TextureAtlas.AtlasRegion;
import com.megacrit.cardcrawl.powers.AbstractPower;
import wocai.util.TextureLoader;

abstract class TaijiPower extends AbstractPower {
    protected void loadTaiji(String icon) {
        String path = "wocai/images/powers/";
        region48 = new AtlasRegion(TextureLoader.getTexture(path + icon + ".png"), 0, 0, 48, 48);
        region128 = new AtlasRegion(TextureLoader.getTexture(path + "large/" + icon + ".png"), 0, 0, 128, 128);
    }
}
