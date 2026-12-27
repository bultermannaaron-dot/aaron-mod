package de.aaron.auktions;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.MutableText;
import net.minecraft.text.StyleSpriteSource;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/** Gemeinsame Zeichenhilfen für die Giveaway-Fenster. */
final class Ui {
    static final int W = 400, H = 236, WHITE = 0xFFFFFFFF, GRAY = 0xFFDCECFA;
    static MutableText t(String s) {
        StyleSpriteSource font = new StyleSpriteSource.Font(Identifier.of("aaronsauktions", "ui"));
        return Text.literal(s).styled(st -> st.withFont(font));
    }
    static void text(DrawContext c, String s, int x, int y, int color) {
        c.drawTextWithShadow(MinecraftClient.getInstance().textRenderer, t(s), x, y, Design.c(color));
    }
    static void center(DrawContext c, String s, int x, int y, int color) {
        c.drawCenteredTextWithShadow(MinecraftClient.getInstance().textRenderer, t(s), x, y, Design.c(color));
    }
    static void button(DrawContext c, String s, int x, int y, int w, int h, int color) {
        Rounded.fill(c, x, y, w, h, 7, color);
        center(c, s, x + w / 2, y + (h - 7) / 2, WHITE);
    }
    static boolean in(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }
    /** Fenster mit Verlauf, Schnee und AARON-Logo. */
    static void window(DrawContext c, int sw, int sh, int x, int y, int logoX) {
        int[] th = AuktionScreen.C[AuktionScreen.theme];
        Snow.render(c, 0, 0, sw, sh, 90);
        Rounded.fill(c, x - 1, y - 1, W + 2, H + 2, 13, th[3]);
        Rounded.gradient(c, x, y, W, H, 12, th[0], th[1], th[2]);
        Snow.render(c, x, y, W, H, 45);
        c.drawTexture(RenderPipelines.GUI_TEXTURED, Identifier.of("aaronsauktions", Design.logo()),
                x + logoX, y + 8, 0, 0, 80, 24, 400, 120, 400, 120);
    }
}
