package de.aaron.auktions;

import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;

public class AntiLeakScreen extends Screen {
    // Diese Werte in deiner Block-Tausch-Logik abfragen
    public static boolean ores = true, bedrock = true;
    public static boolean enabled() { return AuktionScreen.ON[2]; }

    public AntiLeakScreen() { super(Text.literal("Anti-Leak")); }

    private static void toggle(DrawContext c, int x, int y, boolean on) {
        Rounded.fill(c, x, y, 34, 16, 8, on ? 0xFF2FA8E8 : 0xFF6C809B);
        Rounded.fill(c, x + (on ? 20 : 2), y + 2, 12, 12, 6, Ui.WHITE);
    }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        int x = (width - Ui.W) / 2, y = (height - Ui.H) / 2;
        boolean on = enabled();
        Ui.window(c, width, height, x, y, 160);
        Ui.center(c, "Anti-Leak", x + 200, y + 36, Ui.WHITE);

        Rounded.gradient(c, x + 8, y + 50, 384, 40, 10, 0xD92FA9C4, 0xD9217C9E);
        Ui.text(c, on ? "Schutz ist aktiv" : "Schutz ist aus", x + 18, y + 58, on ? 0xFF7CF5D0 : 0xFFFFB4B4);
        Ui.text(c, "Erze und Bedrock sehen aus wie Stein.", x + 18, y + 74, Ui.GRAY);
        toggle(c, x + 346, y + 62, on);

        Rounded.gradient(c, x + 8, y + 96, 220, 110, 10, 0xCC3568B8, 0xCC2C3276);
        Ui.text(c, "Erze tarnen", x + 18, y + 110, Ui.WHITE);
        toggle(c, x + 184, y + 106, ores);
        Ui.text(c, "Bedrock tarnen", x + 18, y + 136, Ui.WHITE);
        toggle(c, x + 184, y + 132, bedrock);

        Rounded.gradient(c, x + 234, y + 96, 158, 110, 10, 0xE6414391, 0xE6262A66);
        Ui.center(c, "Vorschau", x + 313, y + 104, 0xFF8ED8FF);
        boolean rock = Util.getMeasuringTimeMs() / 2000 % 2 == 1; // wechselt alle 2 s
        boolean hidden = on && (rock ? bedrock : ores);
        String icon = "prev_stone";
        int bob = (int) Math.round(Math.sin(Util.getMeasuringTimeMs() / 500.0) * 2);
        c.drawTexture(RenderPipelines.GUI_TEXTURED, Identifier.of("aaronsauktions", "textures/gui/" + icon + ".png"),
                x + 285, y + 122 + bob, 0, 0, 56, 56, 192, 192, 192, 192);
        Ui.center(c, (rock ? "Bedrock" : "Diamanterz") + (hidden ? ": getarnt" : ": sichtbar"),
                x + 313, y + 188, Ui.WHITE);

        Ui.button(c, "Menü", x + 8, y + 214, 64, 15, 0xFF4C6F9E);
        Ui.button(c, "Schließen", x + 328, y + 214, 64, 15, 0xFF414391);
        super.render(c, mx, my, delta);
    }

    @Override
    public boolean mouseClicked(Click k, boolean doubled) {
        if (k.button() != 0) return super.mouseClicked(k, doubled);
        double x = k.x() - (width - Ui.W) / 2, y = k.y() - (height - Ui.H) / 2;
        boolean changed = true;
        if (Ui.in(x, y, 346, 62, 34, 16)) AuktionScreen.ON[2] = !AuktionScreen.ON[2];
        else if (Ui.in(x, y, 184, 106, 34, 16)) ores = !ores;
        else if (Ui.in(x, y, 184, 132, 34, 16)) bedrock = !bedrock;
        else changed = false;
        if (changed && client.world != null) client.worldRenderer.reload(); // Blöcke neu zeichnen
        if (Ui.in(x, y, 8, 214, 64, 15)) client.setScreen(new AuktionScreen());
        if (Ui.in(x, y, 328, 214, 64, 15)) close();
        return true;
    }

    @Override
    public boolean shouldPause() { return false; }
}
