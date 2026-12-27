package de.aaron.auktions;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Util;
import java.util.ArrayList;
import java.util.List;

/** Nur die Anzeige. Gebote und Ende kommen aus deiner Auktions-Logik. */
public class AuktionLaeuftScreen extends Screen {
    public static final List<String> ZAHLUNGEN = new ArrayList<>();
    public static String bieter = null;
    public static long gebot = 0;
    private final ItemStack item;
    private final long start, total;
    private long end;
    private final String info;
    private boolean autoAd = false;

    public AuktionLaeuftScreen(ItemStack item, long start, int seconds, boolean stack, boolean antiSnipe, String extra) {
        super(Text.literal("Auktion läuft"));
        this.item = item;
        this.start = start;
        this.total = Math.max(1, seconds) * 1000L;
        this.end = Util.getMeasuringTimeMs() + total;
        this.info = (stack ? "Stacking" : "Kein Stacking") + (antiSnipe ? "  |  Anti-Snipe +" + extra + " s" : "");
    }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        int x = (width - Ui.W) / 2, y = (height - Ui.H) / 2;
        int[] th = AuktionScreen.C[AuktionScreen.theme];
        long left = Math.max(0, end - Util.getMeasuringTimeMs());
        Snow.render(c, 0, 0, width, height, 90);
        Rounded.fill(c, x - 1, y - 1, Ui.W + 2, Ui.H + 2, 13, th[3]);
        Rounded.gradient(c, x, y, Ui.W, Ui.H, 12, th[0], th[1], th[2]);
        Snow.render(c, x, y, Ui.W, Ui.H, 45);

        String me = client.getSession().getUsername();
        long next = bieter == null ? start : gebot + 1;
        Ui.text(c, me + "'s Auktion", x + 14, y + 13, Ui.WHITE);
        Rounded.fill(c, x + 296, y + 8, 96, 18, 9, 0xD90C1C31);
        long sec = (left + 999) / 1000;
        Ui.center(c, (left > 0 ? "● LÄUFT  " : "ENDE  ") + String.format("%02d:%02d", sec / 60, sec % 60),
                x + 344, y + 13, left > 0 ? 0xFF7CF5D0 : 0xFFFFB4B4);
        Ui.text(c, bieter == null ? "Kein Gebot, ab $" + start : bieter + ": $" + gebot, x + 14, y + 33, 0xFFFFD45A);
        String pay = "Bieten: /pay " + me;
        Ui.text(c, pay, x + 386 - textRenderer.getWidth(Ui.t(pay)), y + 33, Ui.GRAY);
        Rounded.fill(c, x + 10, y + 46, 380, 6, 3, 0xD90C1C31);
        int bar = (int) (380 * left / total);
        if (bar > 5) Rounded.fill(c, x + 10, y + 46, Math.min(380, bar), 6, 3, 0xFF8ED8FF);

        Rounded.gradient(c, x + 8, y + 58, 160, 90, 10, 0xD92FA9C4, 0xD9217C9E);
        c.drawItem(item, x + 80, y + 66);
        String name = item.isEmpty() ? "Kein Item" : item.getCount() + "x " + item.getName().getString();
        Ui.center(c, name, x + 88, y + 92, Ui.WHITE);
        Ui.center(c, "Nächstes Gebot ab $" + next, x + 88, y + 108, Ui.GRAY);
        Ui.center(c, info, x + 88, y + 128, 0xFF7CF5D0);

        Rounded.gradient(c, x + 8, y + 154, 160, 54, 10, 0xE6414391, 0xE6262A66);
        Ui.text(c, "★ Höchstbietender", x + 18, y + 162, 0xFF8ED8FF);
        Ui.text(c, bieter == null ? "Noch kein Gebot" : bieter, x + 18, y + 177, Ui.WHITE);
        Ui.text(c, bieter == null ? "Startgebot $" + start : "$" + gebot, x + 18, y + 192, 0xFFFFD45A);

        Rounded.gradient(c, x + 174, y + 58, 218, 150, 10, 0xCC3568B8, 0xCC2C3276);
        Ui.text(c, "Zahlungen", x + 184, y + 68, 0xFF8ED8FF);
        String count = String.valueOf(ZAHLUNGEN.size());
        Ui.text(c, count, x + 382 - textRenderer.getWidth(Ui.t(count)), y + 68, Ui.GRAY);
        if (ZAHLUNGEN.isEmpty()) Ui.text(c, "Noch keine Zahlungen", x + 184, y + 86, Ui.GRAY);
        for (int i = 0; i < Math.min(9, ZAHLUNGEN.size()); i++) // neueste zuerst
            Ui.text(c, ZAHLUNGEN.get(ZAHLUNGEN.size() - 1 - i), x + 184, y + 86 + i * 13, Ui.WHITE);

        Ui.button(c, "Beenden", x + 8, y + 214, 62, 15, 0xFFC4556A);
        Ui.button(c, "Bewerben", x + 74, y + 214, 68, 15, 0xFF3BA0E3);
        Ui.button(c, "Auto-Werbung: " + (autoAd ? "AN" : "AUS"), x + 146, y + 214, 112, 15, 0xFF5A6FD0);
        Ui.button(c, "Menü", x + 262, y + 214, 62, 15, 0xFF4C6F9E);
        Ui.button(c, "Schließen", x + 328, y + 214, 64, 15, 0xFF414391);
        super.render(c, mx, my, delta);
    }

    @Override
    public boolean mouseClicked(Click k, boolean doubled) {
        if (k.button() != 0) return super.mouseClicked(k, doubled);
        double x = k.x() - (width - Ui.W) / 2, y = k.y() - (height - Ui.H) / 2;
        if (Ui.in(x, y, 8, 214, 62, 15)) { end = 0; /* TODO: Auktion beenden */ }
        if (Ui.in(x, y, 74, 214, 68, 15)) { /* TODO: Bewerben */ }
        if (Ui.in(x, y, 146, 214, 112, 15)) autoAd = !autoAd;
        if (Ui.in(x, y, 262, 214, 62, 15)) client.setScreen(new AuktionScreen());
        if (Ui.in(x, y, 328, 214, 64, 15)) close();
        return true;
    }

    @Override
    public boolean shouldPause() { return false; }
}
