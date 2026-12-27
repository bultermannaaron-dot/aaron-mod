package de.aaron.auktions;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

/** Zeichnet geglättete Rundungen in echter Bildschirmauflösung. */
public final class Rounded {
    private Rounded() {}

    public static void gradient(DrawContext ctx, int x, int y, int w, int h, int radius, int... stops) {
        int s = (int) MinecraftClient.getInstance().getWindow().getScaleFactor();
        ctx.getMatrices().pushMatrix();
        ctx.getMatrices().scale(1f / s, 1f / s);
        int px = x * s, py = y * s, pw = w * s, ph = h * s;
        int r = Math.min(radius * s, Math.min(pw, ph) / 2);
        for (int row = 0; row < ph; row++) {
            float f = row / (float) Math.max(1, ph - 1);
            float pos = f * (stops.length - 1);
            int seg = Math.min((int) pos, stops.length - 2);
            int top = Design.c(stops[seg]), bottom = Design.c(stops[seg + 1]);
            int color = 0;
            for (int sh = 0; sh <= 24; sh += 8) {
                int a = (top >>> sh) & 255, b = (bottom >>> sh) & 255;
                color |= Math.round(a + (b - a) * (pos - seg)) << sh;
            }
            int k = Math.min(row, ph - 1 - row);
            double edge = 0;
            if (k < r) { double dy = r - k - 0.5; edge = r - Math.sqrt(r * r - dy * dy); }
            int full = (int) Math.ceil(edge);
            ctx.fill(px + full, py + row, px + pw - full, py + row + 1, color);
            int soft = (Math.round((color >>> 24) * (float) (full - edge)) << 24) | (color & 0xFFFFFF);
            if (full > 0) {
                ctx.fill(px + full - 1, py + row, px + full, py + row + 1, soft);
                ctx.fill(px + pw - full, py + row, px + pw - full + 1, py + row + 1, soft);
            }
        }
        ctx.getMatrices().popMatrix();
    }

    public static void fill(DrawContext ctx, int x, int y, int w, int h, int radius, int color) {
        color = Design.c(color);
        int s = (int) MinecraftClient.getInstance().getWindow().getScaleFactor();
        ctx.getMatrices().pushMatrix();
        ctx.getMatrices().scale(1f / s, 1f / s);
        int px = x * s, py = y * s, pw = w * s, ph = h * s;
        int r = Math.min(radius * s, Math.min(pw, ph) / 2);

        ctx.fill(px, py + r, px + pw, py + ph - r, color);
        for (int row = 0; row < r; row++) {
            double dy = r - row - 0.5;
            double edge = r - Math.sqrt(r * r - dy * dy); // Einzug der Zeile
            int full = (int) Math.ceil(edge);
            float cover = (float) (full - edge);          // Deckung des Randpixels
            int soft = (Math.round((color >>> 24) * cover) << 24) | (color & 0xFFFFFF);

            for (int yy : new int[]{py + row, py + ph - 1 - row}) {
                ctx.fill(px + full, yy, px + pw - full, yy + 1, color);
                if (cover > 0.01f) {
                    ctx.fill(px + full - 1, yy, px + full, yy + 1, soft);
                    ctx.fill(px + pw - full, yy, px + pw - full + 1, yy + 1, soft);
                }
            }
        }
        ctx.getMatrices().popMatrix();
    }
}
