package wocai.relics;

import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.nio.ByteBuffer;

/** Small, self-contained icons. Cache textures across shops, rewards and relic copies. */
final class SouvenirArt {
    static final int FULL = 0, SMALL = 1, FLAT = 2, HIPPO = 3, WATCH = 4;
    private static final Texture[][] cache = new Texture[5][2];
    private static final Color INK = new Color(0x261d35);

    static int stage(int act) { return Math.max(FULL, Math.min(FLAT, act - 1)); }

    static Texture texture(int id, int size) {
        int index = size == 128 ? 0 : 1;
        if (cache[id][index] == null) {
            BufferedImage icon = draw(id, size);
            Pixmap map = new Pixmap(size, size, Pixmap.Format.RGBA8888);
            try {
                ByteBuffer pixels = map.getPixels();
                for (int y = 0; y < size; ++y)
                    for (int x = 0; x < size; ++x) {
                        int argb = icon.getRGB(x, y);
                        pixels.put((byte)(argb >>> 16)).put((byte)(argb >>> 8))
                                .put((byte)argb).put((byte)(argb >>> 24));
                    }
                pixels.flip();
                Texture image = new Texture(map);
                image.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
                cache[id][index] = image;
            } finally {
                map.dispose();
            }
        }
        return cache[id][index];
    }

    static BufferedImage draw(int id, int size) {
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.scale(size / 128.0, size / 128.0);
            g.setStroke(new BasicStroke(5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            if (id == HIPPO) hippo(g);
            else if (id == WATCH) watch(g);
            else balloon(g, id);
        } finally { g.dispose(); }
        return img;
    }

    private static void oval(Graphics2D g, int x, int y, int w, int h, int color) {
        g.setColor(new Color(color));
        g.fillOval(x, y, w, h);
        g.setColor(INK);
        g.drawOval(x, y, w, h);
    }

    private static void balloon(Graphics2D g, int stage) {
        boolean flat = stage == FLAT;
        int knot = flat ? 80 : 86;
        CubicCurve2D thread = new CubicCurve2D.Float(65, knot, 37, 97, 92, 105, 50, 117);
        g.setColor(INK);
        g.setStroke(new BasicStroke(7));
        g.draw(thread);
        g.setStroke(new BasicStroke(3));
        g.setColor(new Color(0xffe3af));
        g.draw(thread);
        g.setStroke(new BasicStroke(5, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.translate(64, knot);
        g.rotate(flat ? 0.42 : -0.12);
        g.scale(stage == SMALL ? 0.72 : 1, stage == FULL ? 1 : flat ? 0.46 : 0.78);
        Path2D.Float skin = new Path2D.Float();
        skin.moveTo(0, 0);
        if (flat) {
            skin.curveTo(-15, -37, -55, -6, -49, -40);
            skin.curveTo(-45, -68, -21, -41, -11, -63);
            skin.curveTo(10, -86, 27, -31, 48, -42);
            skin.curveTo(58, -16, 18, -16, 0, 0);
        } else {
            skin.curveTo(-45, -14, -51, -77, 0, -77);
            skin.curveTo(51, -77, 45, -14, 0, 0);
        }
        skin.lineTo(9, 10);
        skin.lineTo(-9, 10);
        skin.closePath();
        g.setPaint(new GradientPaint(-16, -70, new Color(0x64e4ff), 17, -8, new Color(0x1752c6)));
        g.fill(skin);
        g.setColor(INK);
        g.draw(skin);
        g.setColor(new Color(0xd7feff));
        if (flat) g.drawLine(-31, -35, -4, -42);
        else g.draw(new QuadCurve2D.Float(-24, -46, -23, -61, -10, -65));
    }

    private static void hippo(Graphics2D g) {
        oval(g, 18, 18, 26, 29, 0xcc92f6);
        oval(g, 84, 18, 26, 29, 0xcc92f6);
        oval(g, 19, 23, 90, 79, 0x9460d6);
        oval(g, 37, 48, 5, 9, 0x2e2246);
        oval(g, 86, 48, 5, 9, 0x2e2246);
        oval(g, 35, 91, 16, 21, 0xfff1db);
        oval(g, 77, 91, 16, 21, 0xfff1db);
        oval(g, 11, 59, 106, 44, 0xd092f3);
        oval(g, 35, 73, 8, 6, 0x673c89);
        oval(g, 85, 73, 8, 6, 0x673c89);
        g.setColor(new Color(0xf0d6ff));
        g.drawLine(48, 35, 58, 32);
    }

    private static void watch(Graphics2D g) {
        g.rotate(0.3, 64, 64);
        g.setColor(INK);
        g.fillRoundRect(39, 6, 50, 116, 15, 15);
        g.setColor(new Color(0x936637));
        g.fillRoundRect(48, 9, 32, 110, 10, 10);
        oval(g, 25, 25, 78, 78, 0xffca68);
        oval(g, 33, 33, 62, 62, 0x20304a);
        g.setColor(new Color(0x8ffaff));
        g.drawLine(64, 45, 64, 64);
        g.drawLine(64, 64, 79, 70);
        g.fillOval(58, 58, 12, 12);
    }
}
