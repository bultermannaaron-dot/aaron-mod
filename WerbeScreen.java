package de.aaron.auktions;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import java.util.Locale;

public class WerbeScreen extends Screen {
    private static final int[] SEK = {30, 60, 120};
    private String wort = "", sek = "" + WerbeLogik.sekunden;
    private int focus = 0; // 1 = Filterwort, 2 = Werbetext, 3 = Sekunden

    public WerbeScreen() { super(Text.literal("Werbung")); }

    private static void toggle(DrawContext c, int x, int y, boolean on) {
        Rounded.fill(c, x, y, 34, 16, 8, on ? 0xFF2FA8E8 : 0xFF6C809B);
        Rounded.fill(c, x + (on ? 20 : 2), y + 2, 12, 12, 6, Ui.WHITE);
    }
    private static String ende(String s, int n) { return s.length() > n ? "…" + s.substring(s.length() - n) : s; }
    private static String anfang(String s, int n) { return s.length() > n ? s.substring(0, n) + "…" : s; }

    private static void feld(DrawContext c, int x, int y, int w, String s, String leer, boolean aktiv) {
        if (aktiv) Rounded.fill(c, x - 1, y - 1, w + 2, 19, 8, 0xFF8ED8FF);
        Rounded.fill(c, x, y, w, 17, 7, 0xFF0C1C31);
        Ui.text(c, s.isEmpty() && !aktiv ? leer : s + (aktiv ? "_" : ""), x + 6, y + 5, s.isEmpty() ? 0xFF8CA3BD : Ui.WHITE);
    }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        int x = (width - Ui.W) / 2, y = (height - Ui.H) / 2;
        Ui.window(c, width, height, x, y, 160);
        Ui.center(c, "Werbung", x + 200, y + 36, Ui.WHITE);

        Rounded.gradient(c, x + 8, y + 50, 188, 158, 10, 0xD92FA9C4, 0xD9245A8E);
        Ui.text(c, "Adblocker", x + 18, y + 60, Ui.WHITE);
        toggle(c, x + 152, y + 56, AuktionScreen.ON[3]);
        Ui.text(c, "Geblockt: " + WerbeLogik.geblockt, x + 18, y + 80, 0xFF7CF5D0);
        Ui.text(c, WerbeLogik.letzte.isEmpty() ? "Noch nichts geblockt" : anfang(WerbeLogik.letzte, 30), x + 18, y + 94, Ui.GRAY);
        feld(c, x + 18, y + 112, 144, wort, "Filterwort …", focus == 1);
        Ui.button(c, "+", x + 167, y + 112, 19, 17, 0xFF5A6FD0);
        for (int i = 0; i < WerbeLogik.WOERTER.size(); i++)
            Ui.button(c, anfang(WerbeLogik.WOERTER.get(i), 9) + "  ✕", x + 18 + i % 2 * 86, y + 136 + i / 2 * 21, 82, 17, 0xFF414391);

        Rounded.gradient(c, x + 204, y + 50, 188, 158, 10, 0xE66470C8, 0xE6262A66);
        Ui.text(c, "Auto-Werbung", x + 214, y + 60, Ui.WHITE);
        toggle(c, x + 348, y + 56, AuktionScreen.ON[4]);
        feld(c, x + 214, y + 78, 168, ende(WerbeLogik.text, 28), "Dein Werbetext …", focus == 2);
        Ui.text(c, "Vorschau", x + 214, y + 102, 0xFF8ED8FF);
        Ui.text(c, anfang(client.getSession().getUsername() + ": " + WerbeLogik.text, 32), x + 214, y + 114, Ui.GRAY);
        feld(c, x + 214, y + 130, 42, sek, "30", focus == 3);
        Ui.text(c, "Sek", x + 260, y + 135, Ui.GRAY);
        for (int i = 0; i < SEK.length; i++)
            Ui.button(c, SEK[i] + " s", x + 280 + i * 35, y + 130, 32, 17,
                    WerbeLogik.sekunden == SEK[i] ? 0xFF2FA8E8 : 0xFF4C6F9E);
        long rest = WerbeLogik.rest();
        Ui.text(c, rest < 0 ? "Pausiert" : String.format("Nächste in %02d:%02d", rest / 60, rest % 60), x + 214, y + 155, Ui.WHITE);
        Rounded.fill(c, x + 214, y + 167, 168, 5, 2, 0xD90C1C31);
        if (rest >= 0) {
            int bar = (int) (168 * (1 - rest / (double) WerbeLogik.sekunden));
            if (bar > 4) Rounded.fill(c, x + 214, y + 167, bar, 5, 2, 0xFF8ED8FF);
        }
        Ui.button(c, "Jetzt senden", x + 214, y + 182, 168, 17, 0xFF3BA0E3);

        Ui.button(c, "Menü", x + 8, y + 214, 64, 15, 0xFF4C6F9E);
        Ui.button(c, "Schließen", x + 328, y + 214, 64, 15, 0xFF414391);
        super.render(c, mx, my, delta);
    }

    // unter 30 s wird auf 30 s gesetzt (Schutz vor Spam-Kicks)
    private void setzeSekunden() {
        WerbeLogik.sekunden = Math.max(30, Integer.parseInt("0" + sek));
        WerbeLogik.neuPlanen();
    }

    private void hinzu() {
        String w = wort.trim().toLowerCase(Locale.ROOT);
        if (w.length() >= 2 && WerbeLogik.WOERTER.size() < 6 && !WerbeLogik.WOERTER.contains(w)) {
            WerbeLogik.WOERTER.add(w);
            wort = "";
        }
    }

    @Override
    public boolean mouseClicked(Click k, boolean doubled) {
        if (k.button() != 0) return super.mouseClicked(k, doubled);
        double x = k.x() - (width - Ui.W) / 2, y = k.y() - (height - Ui.H) / 2;
        focus = Ui.in(x, y, 18, 112, 144, 17) ? 1 : Ui.in(x, y, 214, 78, 168, 17) ? 2 : Ui.in(x, y, 214, 130, 42, 17) ? 3 : 0;
        if (Ui.in(x, y, 152, 56, 34, 16)) AuktionScreen.ON[3] = !AuktionScreen.ON[3];
        if (Ui.in(x, y, 348, 56, 34, 16)) { AuktionScreen.ON[4] = !AuktionScreen.ON[4]; WerbeLogik.neuPlanen(); }
        if (Ui.in(x, y, 167, 112, 19, 17)) hinzu();
        for (int i = 0; i < WerbeLogik.WOERTER.size(); i++)
            if (Ui.in(x, y, 18 + i % 2 * 86, 136 + i / 2 * 21, 82, 17)) { WerbeLogik.WOERTER.remove(i); break; }
        for (int i = 0; i < SEK.length; i++)
            if (Ui.in(x, y, 280 + i * 35, 130, 32, 17)) { sek = "" + SEK[i]; setzeSekunden(); }
        if (Ui.in(x, y, 214, 182, 168, 17)) WerbeLogik.senden();
        if (Ui.in(x, y, 8, 214, 64, 15)) client.setScreen(new AuktionScreen());
        if (Ui.in(x, y, 328, 214, 64, 15)) close();
        return true;
    }

    @Override
    public boolean charTyped(CharInput in) {
        if (focus == 1 && wort.length() < 20) wort += in.asString();
        if (focus == 2 && WerbeLogik.text.length() < 100) WerbeLogik.text += in.asString();
        if (focus == 3 && sek.length() < 4 && "0123456789".contains(in.asString())) { sek += in.asString(); setzeSekunden(); }
        return true;
    }

    @Override
    public boolean keyPressed(KeyInput in) {
        if (in.key() == 259) { // Rücktaste
            if (focus == 3 && !sek.isEmpty()) { sek = sek.substring(0, sek.length() - 1); setzeSekunden(); return true; }
            if (focus == 1 && !wort.isEmpty()) { wort = wort.substring(0, wort.length() - 1); return true; }
            if (focus == 2 && !WerbeLogik.text.isEmpty()) {
                WerbeLogik.text = WerbeLogik.text.substring(0, WerbeLogik.text.length() - 1);
                return true;
            }
        }
        if (in.key() == 257 && focus == 1) { hinzu(); return true; } // Enter
        return super.keyPressed(in);
    }

    @Override
    public boolean shouldPause() { return false; }
}
