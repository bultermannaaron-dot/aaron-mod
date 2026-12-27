package de.aaron.auktions;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.MutableText;
import net.minecraft.text.StyleSpriteSource;
import net.minecraft.text.Text;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;

public class AuktionNeuScreen extends Screen {
    private static final int W = 400, H = 236, WHITE = 0xFFFFFFFF, GRAY = 0xFFBFD6EA;
    private static final int[] QUICK = {1, 5, 10, 30, 60};
    // Felder: 0 Min, 1 Sek, 2 Startgebot, 3 Verlängerung
    private final String[] value = {"1", "0", "1", "10"};
    private static final int[][] FIELD = {{250, 75, 40}, {316, 75, 40}, {284, 117, 100}, {336, 180, 48}};
    private int focus = -1;
    private ItemStack item = ItemStack.EMPTY;
    private boolean stack = true, antiSnipe = true, autoAd = false, hide = false;

    public AuktionNeuScreen() { super(Text.literal("Neue Auktion")); }

    private static MutableText t(String s) {
        StyleSpriteSource font = new StyleSpriteSource.Font(Identifier.of("aaronsauktions", "ui"));
        return Text.literal(s).styled(st -> st.withFont(font));
    }
    private int left() { return (width - W) / 2; }
    private int top()  { return (height - H) / 2; }
    private void box(DrawContext c, int x, int y, int w, int h, int r, int color) {
        Rounded.fill(c, left() + x, top() + y, w, h, r, color);
    }
    private void text(DrawContext c, String s, int x, int y, int color) {
        c.drawTextWithShadow(textRenderer, t(s), left() + x, top() + y, Design.c(color));
    }
    private void button(DrawContext c, String s, int x, int y, int w, int h, int color) {
        box(c, x, y, w, h, 7, color);
        c.drawCenteredTextWithShadow(textRenderer, t(s), left() + x + w / 2, top() + y + (h - 7) / 2, WHITE);
    }

    /** "2.5m" -> 2500000, ungültig -> 0 */
    private static long money(String s) {
        if (s.isEmpty()) return 0;
        char last = Character.toLowerCase(s.charAt(s.length() - 1));
        long f = last == 'k' ? 1_000L : last == 'm' ? 1_000_000L : last == 'b' ? 1_000_000_000L : 1;
        try {
            return Math.round(Double.parseDouble((f > 1 ? s.substring(0, s.length() - 1) : s).replace(',', '.')) * f);
        } catch (NumberFormatException e) { return 0; }
    }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        int[] th = AuktionScreen.C[AuktionScreen.theme];
        Snow.render(c, 0, 0, width, height, 90);
        box(c, -1, -1, W + 2, H + 2, 13, th[3]);
        Rounded.gradient(c, left(), top(), W, H, 12, th[0], th[1], th[2]);
        Snow.render(c, left(), top(), W, H, 45);

        Rounded.gradient(c, left() + 8, top() + 8, 104, 32, 9, 0xE6414391, 0xE6262A66);
        text(c, "Aaron", 16, 13, 0xFF8ED8FF);
        text(c, hide ? "$•••" : "$0", 16, 27, 0xFFFFD45A); // TODO: echte Einnahmen
        button(c, hide ? "Show" : "Hide", 70, 23, 36, 13, 0xFF5A6FD0);
        c.drawCenteredTextWithShadow(textRenderer, t("Neue Auktion"), left() + 200, top() + 16, WHITE);

        Rounded.gradient(c, left() + 8, top() + 44, 384, 24, 9, 0xD92FA9C4, 0xD9217C9E);
        text(c, "Item", 16, 52, WHITE);
        text(c, item.isEmpty() ? "(kein Item gewählt)" : item.getCount() + "x " + item.getName().getString(), 50, 52, GRAY);
        button(c, "Item wählen", 284, 47, 100, 18, 0xFF5A6FD0);

        Rounded.gradient(c, left() + 8, top() + 72, 384, 130, 10, 0xCC3568B8, 0xCC2C3276);
        String[] labels = {"Zeit", "Schnellwahl", "Startgebot", "Stack payments",
                "Anti-Snipe (Gebot in den letzten 3 s verlängert)", "Verlängerung (Sekunden)"};
        for (int i = 0; i < labels.length; i++) text(c, labels[i], 16, 80 + i * 21, WHITE);
        for (int i = 0; i < 4; i++) {
            int[] f = FIELD[i];
            if (focus == i) box(c, f[0] - 1, f[1] - 1, f[2] + 2, 19, 8, 0xFF8ED8FF);
            box(c, f[0], f[1], f[2], 17, 7, 0xFF0C1C31);
            text(c, value[i] + (focus == i ? "_" : ""), f[0] + 6, f[1] + 5, WHITE);
        }
        text(c, "Min", 294, 80, GRAY);
        text(c, "Sek", 360, 80, GRAY);
        for (int i = 0; i < QUICK.length; i++)
            button(c, QUICK[i] == 60 ? "1 h" : QUICK[i] + " Min", 182 + i * 41, 96, 38, 17, 0xFF3BA0E3);
        text(c, "(z.B. 5k, 2.5m, 1b)", 68, 122, GRAY);
        text(c, "= $" + money(value[2]), 230, 122, 0xFF7CF5D0);
        button(c, stack ? "AN" : "AUS", 336, 138, 48, 17, stack ? 0xFF2F86C6 : 0xFF6C809B);
        button(c, antiSnipe ? "AN" : "AUS", 336, 159, 48, 17, antiSnipe ? 0xFF2F86C6 : 0xFF6C809B);

        c.drawCenteredTextWithShadow(textRenderer, t("Gebote = /pay, Zahlungen werden im Chat erkannt"),
                left() + 200, top() + 206, GRAY);
        button(c, "Start", 8, 217, 96, 15, 0xFF2FA8E8);
        button(c, "Auto-Werbung: " + (autoAd ? "AN" : "AUS"), 150, 217, 106, 15, 0xFF5A6FD0);
        button(c, "Menü", 262, 217, 60, 15, 0xFF4C6F9E);
        button(c, "Schließen", 328, 217, 64, 15, 0xFF414391);
        super.render(c, mx, my, delta);
    }

    private boolean hit(Click k, int x, int y, int w, int h) {
        double mx = k.x() - left(), my = k.y() - top();
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    @Override
    public boolean mouseClicked(Click k, boolean doubled) {
        if (k.button() != 0) return super.mouseClicked(k, doubled);
        focus = -1;
        for (int i = 0; i < 4; i++)
            if (hit(k, FIELD[i][0], FIELD[i][1], FIELD[i][2], 17)) focus = i;
        for (int i = 0; i < QUICK.length; i++)
            if (hit(k, 182 + i * 41, 96, 38, 17)) { value[0] = "" + QUICK[i]; value[1] = "0"; }
        if (hit(k, 70, 23, 36, 13)) hide = !hide;
        if (hit(k, 336, 138, 48, 17)) stack = !stack;
        if (hit(k, 336, 159, 48, 17)) antiSnipe = !antiSnipe;
        if (hit(k, 150, 217, 106, 15)) autoAd = !autoAd;
        if (hit(k, 284, 47, 100, 18)) client.setScreen(new ItemWahlScreen(this, false, s -> item = s));
        if (hit(k, 8, 217, 96, 15)) { // TODO: hier deine Auktion starten
            client.setScreen(new AuktionLaeuftScreen(item, money(value[2]),
                    Integer.parseInt("0" + value[0]) * 60 + Integer.parseInt("0" + value[1]), stack, antiSnipe, value[3]));
        }
        if (hit(k, 262, 217, 60, 15)) client.setScreen(new AuktionScreen());
        if (hit(k, 328, 217, 64, 15)) close();
        return true;
    }

    @Override
    public boolean charTyped(CharInput in) {
        String s = in.asString();
        String allowed = focus == 2 ? "0123456789.,kmbKMB" : "0123456789";
        if (focus >= 0 && allowed.contains(s) && value[focus].length() < (focus == 2 ? 12 : 4)) value[focus] += s;
        return true;
    }

    @Override
    public boolean keyPressed(KeyInput in) {
        if (in.key() == 259 && focus >= 0 && !value[focus].isEmpty()) {
            value[focus] = value[focus].substring(0, value[focus].length() - 1);
            return true;
        }
        return super.keyPressed(in);
    }

    @Override
    public boolean shouldPause() { return false; }
}
