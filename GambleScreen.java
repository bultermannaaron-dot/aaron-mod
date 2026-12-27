package de.aaron.auktions;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

public class GambleScreen extends Screen {
    private int seite = 0;
    private boolean sicher = false;

    public GambleScreen() { super(Text.literal("Gamble")); }

    private static List<Map.Entry<String, GambleLogik.Stat>> liste(boolean gewinner) {
        Comparator<Map.Entry<String, GambleLogik.Stat>> nach =
                Comparator.comparingLong(e -> gewinner ? e.getValue().gewonnen : e.getValue().verloren);
        return GambleLogik.STATS.entrySet().stream()
                .filter(e -> (gewinner ? e.getValue().gewonnen : e.getValue().verloren) > 0)
                .sorted(nach.reversed()).toList();
    }
    private static int seiten() { return Math.max(1, (Math.max(liste(true).size(), liste(false).size()) + 4) / 5); }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        int x = (width - Ui.W) / 2, y = (height - Ui.H) / 2;
        seite = Math.min(seite, seiten() - 1);
        Ui.window(c, width, height, x, y, 160);
        Ui.center(c, "Gamble", x + 200, y + 36, Ui.WHITE);

        Rounded.gradient(c, x + 8, y + 50, 384, 30, 10, 0xD92FA9C4, 0xD9217C9E);
        Ui.text(c, "Up " + GambleLogik.geld(GambleLogik.up()), x + 18, y + 61, GambleLogik.up() < 0 ? 0xFFFF9A9A : 0xFF9CFFA8);
        Ui.center(c, "W " + GambleLogik.w() + "  |  L " + GambleLogik.l(), x + 200, y + 61, Ui.WHITE);
        Ui.text(c, GambleLogik.an ? "An" : "Aus", x + 326, y + 61, Ui.WHITE);
        Rounded.fill(c, x + 348, y + 57, 34, 16, 8, GambleLogik.an ? 0xFF2FA8E8 : 0xFF6C809B);
        Rounded.fill(c, x + (GambleLogik.an ? 368 : 350), y + 59, 12, 12, 6, Ui.WHITE);

        for (int k = 0; k < 2; k++) {
            int bx = x + 8 + k * 196;
            Rounded.gradient(c, bx, y + 86, 188, 104, 10, 0xCC3568B8, 0xCC2C3276);
            Ui.text(c, k == 0 ? "Meiste gewonnen" : "Meiste verloren", bx + 10, y + 93, 0xFF8ED8FF);
            var l = liste(k == 0);
            if (l.isEmpty()) Ui.text(c, "Noch niemand", bx + 10, y + 110, Ui.GRAY);
            for (int i = seite * 5; i < Math.min(l.size(), seite * 5 + 5); i++) {
                int zy = y + 108 + (i - seite * 5) * 16;
                Ui.text(c, (i + 1) + ". " + l.get(i).getKey(), bx + 10, zy, Ui.WHITE);
                long v = k == 0 ? l.get(i).getValue().gewonnen : l.get(i).getValue().verloren;
                String s = "$" + String.format(java.util.Locale.GERMANY, "%,d", v);
                Ui.text(c, s, bx + 178 - textRenderer.getWidth(Ui.t(s)), zy, 0xFFFFD45A);
            }
        }
        Ui.button(c, "‹", x + 150, y + 194, 22, 15, 0xFF5A6FD0);
        Ui.center(c, "Seite " + (seite + 1) + "/" + seiten(), x + 200, y + 198, Ui.GRAY);
        Ui.button(c, "›", x + 228, y + 194, 22, 15, 0xFF5A6FD0);

        Ui.button(c, "Menü", x + 8, y + 214, 64, 15, 0xFF4C6F9E);
        Ui.button(c, sicher ? "Wirklich löschen?" : "Zurücksetzen", x + 146, y + 214, 108, 15, 0xFFC4556A);
        Ui.button(c, "Schließen", x + 328, y + 214, 64, 15, 0xFF414391);
        super.render(c, mx, my, delta);
    }

    @Override
    public boolean mouseClicked(Click k, boolean doubled) {
        if (k.button() != 0) return super.mouseClicked(k, doubled);
        double x = k.x() - (width - Ui.W) / 2, y = k.y() - (height - Ui.H) / 2;
        if (Ui.in(x, y, 348, 57, 34, 16)) GambleLogik.an = !GambleLogik.an;
        if (Ui.in(x, y, 150, 194, 22, 15) && seite > 0) seite--;
        if (Ui.in(x, y, 228, 194, 22, 15) && seite < seiten() - 1) seite++;
        if (Ui.in(x, y, 146, 214, 108, 15)) {
            if (sicher) GambleLogik.zuruecksetzen();
            sicher = !sicher;
        } else sicher = false;
        if (Ui.in(x, y, 8, 214, 64, 15)) client.setScreen(new AuktionScreen());
        if (Ui.in(x, y, 328, 214, 64, 15)) close();
        return true;
    }

    @Override
    public boolean shouldPause() { return false; }
}
