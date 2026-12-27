package de.aaron.auktions;

import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.MutableText;
import net.minecraft.text.StyleSpriteSource;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class AuktionScreen extends Screen {
    private record Mod(String icon, String name, String a, String b, int cat) {}
    private static final Mod[] MODS = {
        new Mod("gold", "Auktion", "Items per /pay", "versteigern", 1),
        new Mod("gift", "Giveaway", "Items per /msg", "verlosen", 2),
        new Mod("cube", "Anti-Leak", "Erze und Bedrock", "tarnen", 0),
        new Mod("bell", "Adblocker", "Chat-Werbung", "blocken", 4),
        new Mod("horn", "Auto-Werbung", "Werbung automatisch", "senden", 3),
        new Mod("dice", "Gamble", "Zahlungen mit", "/win und /lose", 6)
    };
    private static final String[] CATS = {"Alle Mods", "Auktion", "Giveaway", "Werbung", "Adblocker", "Design", "Gamble"};
    private static final String[] THEMES = Design.NAMEN;
    // {oben, Mitte, unten, Akzent}
    static final int[][] C = {
        {0xFF1E8FA8, 0xFF245A9E, 0xFF1C1F52, 0xFF8ED8FF}, {0xFF1E8FA8, 0xFF245A9E, 0xFF1C1F52, 0xFF8ED8FF}, {0xFF1E8FA8, 0xFF245A9E, 0xFF1C1F52, 0xFF8ED8FF}, {0xFF1E8FA8, 0xFF245A9E, 0xFF1C1F52, 0xFF8ED8FF}
    };
    static final boolean[] ON = new boolean[MODS.length]; // mit deiner Logik verbinden
    static int theme = Design.laden();
    // Verlauf {oben, unten} je Karte
    static final int[][] TONES = {
        {0xE62FA9C4, 0xE61D6F95}, {0xE64C8FE0, 0xE62F5CAA}, {0xE66470C8, 0xE6414391},
        {0xE63BA0E3, 0xE6286AB0}, {0xE65A86B8, 0xE63A5585}, {0xE63E9FB8, 0xE6285E84}
    };

    private static final int W = 400, H = 236, WHITE = 0xFFFFFFFF, GRAY = 0xFFBFD6EA;
    private int cat = 0;
    private String search = "";

    public AuktionScreen() { super(Text.literal("Aaron")); }

    private static MutableText t(String s) {
        StyleSpriteSource font = new StyleSpriteSource.Font(Identifier.of("aaronsauktions", "ui"));
        return Text.literal(s).styled(st -> st.withFont(font));
    }
    private int left() { return (width - W) / 2; }
    private int top()  { return (height - H) / 2; }
    private static boolean in(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }
    private void text(DrawContext ctx, String s, int x, int y, int color) {
        ctx.drawTextWithShadow(textRenderer, t(s), left() + x, top() + y, Design.c(color));
    }
    private void box(DrawContext ctx, int x, int y, int w, int h, int r, int color) {
        Rounded.fill(ctx, left() + x, top() + y, w, h, r, color);
    }
    private void image(DrawContext ctx, String name, int x, int y, int w, int h, int tw, int th) {
        ctx.drawTexture(RenderPipelines.GUI_TEXTURED,
                Identifier.of("aaronsauktions", "textures/gui/" + name + ".png"),
                left() + x, top() + y, 0, 0, w, h, tw, th, tw, th);
    }
    private List<Integer> visible() {
        List<Integer> list = new ArrayList<>();
        for (int i = 0; i < MODS.length; i++)
            if ((cat == 0 || MODS[i].cat() == cat)
                    && MODS[i].name().toLowerCase(Locale.ROOT).contains(search.toLowerCase(Locale.ROOT)))
                list.add(i);
        return list;
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        int[] c = C[theme];
        boolean design = cat == 5;
        Snow.render(ctx, 0, 0, width, height, 90);
        box(ctx, -1, -1, W + 2, H + 2, 13, c[3]);
        Rounded.gradient(ctx, left(), top(), W, H, 12, c[0], c[1], c[2]);
        Snow.render(ctx, left(), top(), W, H, 45);
        box(ctx, 4, 4, 92, H - 8, 9, 0x40000A1A);
        ctx.drawTexture(RenderPipelines.GUI_TEXTURED, Identifier.of("aaronsauktions", Design.logo()),
                left() + 10, top() + 9, 0, 0, 80, 24, 400, 120, 400, 120);
        for (int i = 0; i < CATS.length; i++) {
            if (i == cat) box(ctx, 9, 44 + i * 22, 82, 18, 7, 0x40FFFFFF);
            text(ctx, CATS[i], 18, 49 + i * 22, i == cat ? WHITE : GRAY);
        }
        text(ctx, "1.21.11", 33, 218, GRAY);
        text(ctx, CATS[cat], 108, 14, WHITE);
        box(ctx, 254, 9, 112, 18, 7, 0x40000A1A);
        text(ctx, search.isEmpty() ? "Suchen …" : search + "_", 262, 14, search.isEmpty() ? GRAY : WHITE);
        text(ctx, "✕", 380, 14, WHITE);

        if (design) {
            int aktiv = theme;
            for (int i = 0; i < THEMES.length; i++) {
                int x = 104 + i % 2 * 147, y = 40 + i / 2 * 84;
                if (i == aktiv) box(ctx, x - 2, y - 2, 145, 82, 11, WHITE);
                theme = i; // Kachel im eigenen Design mit Live-Animation
                Rounded.gradient(ctx, left() + x, top() + y, 141, 78, 9, C[i][0], C[i][1], C[i][2]);
                Snow.render(ctx, left() + x, top() + y, 141, 78, 18);
                text(ctx, THEMES[i], x + 8, y + 6, WHITE);
                theme = aktiv;
            }
        } else {
            List<Integer> list = visible();
            for (int n = 0; n < list.size(); n++) {
                int i = list.get(n), x = 104 + (n % 2) * 147, y = 40 + (n / 2) * 48;
                Mod m = MODS[i];
                Rounded.gradient(ctx, left() + x, top() + y, 141, 42, 9, TONES[i][0], TONES[i][1]);
                box(ctx, x + 6, y + 9, 24, 24, 7, 0x40000A1A);
                image(ctx, m.icon(), x + 9, y + 12, 18, 18, 96, 96);
                text(ctx, m.name(), x + 36, y + 6, WHITE);
                text(ctx, m.a(), x + 36, y + 19, GRAY);
                text(ctx, m.b(), x + 36, y + 29, GRAY);
                boolean an = i == 5 ? GambleLogik.an : ON[i];
                box(ctx, x + 116, y + 6, 18, 9, 5, an ? 0xFF4FBFFF : 0xFF6C809B);
                box(ctx, x + (an ? 126 : 117), y + 7, 7, 7, 4, WHITE);
            }
        }
        super.render(ctx, mx, my, delta);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (click.button() != 0) return super.mouseClicked(click, doubled);
        double x = click.x() - left(), y = click.y() - top();
        if (in(x, y, 372, 8, 22, 20)) { close(); return true; }
        for (int i = 0; i < CATS.length; i++)
            if (in(x, y, 9, 44 + i * 22, 82, 18)) {
                cat = i; search = ""; return true; }
        boolean design = cat == 5;
        if (design) {
            for (int i = 0; i < THEMES.length; i++)
                if (in(x, y, 104 + i % 2 * 147, 40 + i / 2 * 84, 141, 78)) { theme = i; Design.speichern(); return true; }
        } else {
            List<Integer> list = visible();
            for (int n = 0; n < list.size(); n++)
                if (in(x, y, 104 + (n % 2) * 147, 40 + (n / 2) * 48, 141, 42)) {
                    int i = list.get(n);
                    if (i == 0) { client.setScreen(new AuktionNeuScreen()); return true; }
                    if (i == 1) { client.setScreen(new GiveawayScreen()); return true; }
                    if (i == 1) { client.setScreen(new GiveawayScreen()); return true; }
                    if (i == 2) { client.setScreen(new AntiLeakScreen()); return true; }
                    if (i == 5) { client.setScreen(new GambleScreen()); return true; }
                    if (i >= 3) { client.setScreen(new WerbeScreen()); return true; }
                    ON[i] = !ON[i]; // hier deine Funktion starten/stoppen
                    return true;
                }
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean charTyped(CharInput input) {
        if (search.length() < 18) { search += input.asString(); if (cat == 5) cat = 0; }
        return true;
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        if (input.key() == 259 && !search.isEmpty()) { // Rücktaste
            search = search.substring(0, search.length() - 1);
            return true;
        }
        return super.keyPressed(input);
    }

    @Override
    public boolean shouldPause() { return false; }
}
