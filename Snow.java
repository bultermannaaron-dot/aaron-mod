package de.aaron.auktions;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;

/** Langsam rieselnde, runde Schneeflocken innerhalb einer Fläche. */
public final class Snow {
    private Snow() {}

    private static void schnee(DrawContext ctx, int x, int y, int w, int h, int count) {
        int s = (int) MinecraftClient.getInstance().getWindow().getScaleFactor();
        double time = Util.getMeasuringTimeMs() / 1000.0;
        ctx.getMatrices().pushMatrix();
        ctx.getMatrices().scale(1f / s, 1f / s);
        for (int i = 0; i < count; i++) {
            double a = (i * 0.6180339) % 1, b = (i * 0.3819661 + i * i * 0.0137) % 1;
            double fall = (b + time / (10 + i % 7)) % 1;          // 10-16 s pro Durchlauf
            int px = (int) ((x + 4 + a * (w - 8) + Math.sin(time * 0.6 + i) * 3) * s);
            int py = (int) ((y + 4 + fall * (h - 8)) * s);
            int r = Math.max(2, (int) ((0.6 + (i % 3) * 0.35) * s));
            int color = ((90 + (i % 4) * 35) << 24) | 0xFFFFFF;
            for (int row = -r; row < r; row++) {
                int half = (int) Math.round(Math.sqrt(r * r - (row + 0.5) * (row + 0.5)));
                ctx.fill(px - half, py + row, px + half, py + row + 1, color);
            }
        }
        ctx.getMatrices().popMatrix();
    }

    /** Zeichnet die Animation des gewählten Designs. */
    public static void render(DrawContext ctx, int x, int y, int w, int h, int count) {
        if (AuktionScreen.theme == 0) { schnee(ctx, x, y, w, h, count); return; }
        if (AuktionScreen.theme > 0) { // Hintergrundbild des Designs
            boolean voll = count >= 90;
            int tw = voll ? 960 : 800, th = voll ? 540 : 472;
            String name = new String[]{"", "hell", "space", "sea"}[AuktionScreen.theme];
            bild(ctx, name + (voll ? "_full" : ""), x, y, w, h, 0, tw, th, th);
        }
        int s = (int) MinecraftClient.getInstance().getWindow().getScaleFactor();
        double t = Util.getMeasuringTimeMs() / 1000.0;
        ctx.getMatrices().pushMatrix();
        ctx.getMatrices().scale(1f / s, 1f / s);
        int px = x * s, py = y * s, pw = w * s, ph = h * s;
        if (AuktionScreen.theme == 1) hoelle(ctx, px, py, pw, ph, s, t, count);
        else if (AuktionScreen.theme == 2) weltraum(ctx, px, py, pw, ph, s, t, count);
        else wasser(ctx, px, py, pw, ph, s, t, count);
        ctx.getMatrices().popMatrix();
    }

    private static void oval(DrawContext ctx, double cx, double cy, double rx, double ry, int color) {
        for (int row = (int) -ry; row < ry; row++) {
            double f = (row + 0.5) / ry;
            int half = (int) Math.round(rx * Math.sqrt(Math.max(0, 1 - f * f)));
            ctx.fill((int) cx - half, (int) cy + row, (int) cx + half, (int) cy + row + 1, color);
        }
    }

    private static void bild(DrawContext ctx, String name, int x, int y, int w, int h, int v, int rw, int rh, int th) {
        ctx.drawTexture(RenderPipelines.GUI_TEXTURED, Identifier.of("aaronsauktions", "textures/gui/" + name + ".png"),
                x, y, 0, v, w, h, rw, rh, rw, th);
    }

    private static void hoelle(DrawContext ctx, int x, int y, int w, int h, int s, double t, int count) {
        int frame = (int) (t * 14 % 32), hoch = (int) Math.min(h * 0.16, 34 * s);
        bild(ctx, "feuer", x + 3 * s, y + h - hoch - 2 * s, w - 6 * s, hoch, frame * 120, 400, 120, 3840);
        for (int i = 0; i < count / 3; i++) { // glühende Funken
            double a = (i * 0.618034) % 1, f = (i * 0.381966 + t / (3 + i % 5)) % 1;
            int alpha = (int) (255 * (1 - f));
            double cx = x + 8 * s + a * (w - 16 * s) + Math.sin(t * 2.4 + i) * 5 * s, cy = y + h - 6 * s - f * (h - 12 * s);
            double r = (0.5 + i % 3 * 0.3) * s;
            oval(ctx, cx, cy, r * 2.5, r * 2.5, alpha / 5 << 24 | 0xFF5A00);
            oval(ctx, cx, cy, r, r, alpha << 24 | 0xFFD070);
        }
        for (int lx = 4 * s; lx < w - 4 * s; lx += s) { // wellige Lava
            double welle = Math.sin(lx / (14.0 * s) + t * 1.6) * 1.5 + Math.sin(lx / (6.0 * s) - t * 2.3);
            int oben = y + h - (int) ((6 + welle) * s), unten = y + h - 3 * s;
            ctx.fill(x + lx, oben, x + lx + s, oben + s, 0xFFFFC23C);
            ctx.fill(x + lx, oben + s, x + lx + s, unten, 0xD0E8480A);
        }
        for (int i = 0; i < count / 9; i++) { // Lavablasen, die platzen
            double p = (t / (1.8 + i % 3 * 0.6) + i * 0.381966) % 1;
            double cx = x + 14 * s + (i * 0.618034) % 1 * (w - 28 * s), r = (1 + 3 * p) * s;
            oval(ctx, cx, y + h - 6 * s - p * 3 * s, r, r, (int) (230 * (1 - p * p)) << 24 | 0xFF9A1F);
        }
        for (int i = 0; i < Math.max(1, count / 30); i++) { // Meteoriten
            double p = (t / (4.5 + i) + i * 0.47) % 1;
            if (p > 0.45) continue;
            double q = p / 0.45, cx = x + w * (0.25 + 0.3 * i % 0.7) + q * w * 0.22, cy = y + 8 * s + q * h * 0.5;
            for (int k = 14; k >= 0; k--) // Schweif
                oval(ctx, cx - k * 2.2 * s, cy - k * 2.2 * s * h * 0.5 / (w * 0.22) * 0.5, (2.6 - k * 0.15) * s,
                        (2.6 - k * 0.15) * s, (int) ((1 - q) * (230 - k * 15)) << 24 | (k < 3 ? 0xFFE08A : 0xFF5A14));
        }
        for (int i = 0; i < count / 3; i++) { // Asche rieselt
            double a = (i * 0.7548) % 1, f = (i * 0.5698 + t / (11 + i % 6)) % 1;
            oval(ctx, x + 8 * s + a * (w - 16 * s) + Math.sin(t + i) * 4 * s, y + 6 * s + f * (h - 24 * s),
                    s * 0.8, s * 0.8, 0x70A89890);
        }
    }

    private static void weltraum(DrawContext ctx, int x, int y, int w, int h, int s, double t, int count) {
        for (int i = 0; i < count; i++) { // Sterne blinken hell auf
            double a = (i * 0.618034) % 1, b = (i * 0.381966 + i * i * 0.0137) % 1;
            double glanz = Math.pow(0.5 + 0.5 * Math.sin(t * (1 + i % 4 * 0.5) + i * 1.7), 6);
            int sx = (int) (x + 8 * s + a * (w - 16 * s)), sy = (int) (y + 8 * s + b * (h - 16 * s));
            oval(ctx, sx, sy, s, s, (int) (80 + 175 * glanz) << 24 | 0xFFFFFF);
            if (glanz > 0.3) {
                int arm = (int) (5 * s * glanz), farbe = (int) (200 * glanz) << 24 | 0xFFFFFF;
                oval(ctx, sx, sy, 3 * s * glanz, 3 * s * glanz, (int) (70 * glanz) << 24 | 0xBFD8FF);
                ctx.fill(sx - arm, sy, sx + arm, sy + 1, farbe);
                ctx.fill(sx, sy - arm, sx + 1, sy + arm, farbe);
            }
        }
        int[] planet = {0xD0E8834A, 0xD05AA9FF, 0xD0C07BE8};
        for (int i = 0; i < 3; i++) { // Planeten kreisen langsam
            double w0 = t * Math.PI * 2 / (24 + i * 14) + i * 2.1, r = Math.min(w, h) * (0.04 - i * 0.007);
            double cx = x + w / 2.0 + Math.cos(w0) * w * (0.40 - i * 0.09), cy = y + h / 2.0 + Math.sin(w0) * h * (0.40 - i * 0.09);
            oval(ctx, cx, cy, r, r, planet[i]);
            oval(ctx, cx - r * 0.3, cy - r * 0.3, r * 0.4, r * 0.4, 0x60FFFFFF);
            if (i == 0) oval(ctx, cx, cy, r * 1.9, r * 0.18, 0xC0F5D7A0);
        }
    }

    private static void wasser(DrawContext ctx, int x, int y, int w, int h, int s, double t, int count) {
        for (int i = 0; i < Math.max(8, w / (s * 22)); i += 1) { // wiegender Seetang an den Rändern
            boolean links = i % 2 == 0;
            double bx = links ? x + (8 + i * 4) * s : x + w - (8 + i * 4) * s;
            int lang = (int) Math.min(h * 0.3, (24 + i * 13 % 30) * s);
            for (int k = 0; k < lang && i < 8; k++) {
                double f = k / (double) lang;
                int cx = (int) (bx + Math.sin(t * 1.3 + i + f * 4) * f * 6 * s), half = (int) Math.max(1, 2 * s * (1 - f));
                ctx.fill(cx - half, y + h - 8 * s - k, cx + half, y + h - 8 * s - k + 1, i % 3 == 0 ? 0xE02FA36B : 0xE01F7F5C);
            }
        }
        for (int i = 0; i < Math.max(2, count / 7); i++) {
            double f = (i * 0.381966 + t / (16 + i % 5 * 4)) % 1;
            boolean rechts = i % 2 == 0;
            int fw = (20 + i % 3 * 6) * s, fh = fw * 56 / 96;
            int fx = (int) (x + 3 * s + (rechts ? f : 1 - f) * (w - fw - 6 * s));
            int fy = (int) (y + 10 * s + (i * 0.618034) % 1 * (h - fh - 34 * s) + Math.sin(t * 1.6 + i) * 4 * s);
            bild(ctx, "fisch" + i % 4 + (rechts ? "" : "l"), fx, fy, fw, fh, 0, 96, 56, 56);
        }
        for (int i = 0; i < count / 3; i++) { // Luftblasen mit Glanz
            double a = (i * 0.618034) % 1, f = (i * 0.381966 + t / (7 + i % 6)) % 1;
            double r = (1 + i % 4 * 0.6) * s;
            double cx = x + 10 * s + a * (w - 20 * s) + Math.sin(t * 1.5 + i) * 3 * s, cy = y + h - 8 * s - f * (h - 16 * s);
            oval(ctx, cx, cy, r, r, 0x50D8FFFF);
            oval(ctx, cx - r * 0.35, cy - r * 0.35, r * 0.3, r * 0.3, 0xD0FFFFFF);
        }
    }
}
