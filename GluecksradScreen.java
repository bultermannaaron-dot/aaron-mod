package de.aaron.auktions;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.util.Util;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class GluecksradScreen extends Screen {
    public static final List<String> NAMES = new ArrayList<>();
    private static final int[] COLORS = {0xFF2FA9C4, 0xFF4C8FE0, 0xFF6470C8, 0xFF286AB0, 0xFF5A86B8, 0xFF414391};
    private static final int R = 92;
    private static final double TAU = Math.PI * 2, SPIN_MS = 6000;

    private List<String> names = List.of();
    private double rot, from, to;
    private long spinStart = -1, last = Util.getMeasuringTimeMs();
    private String winner = null, pending;

    public GluecksradScreen() { super(Text.literal("Glücksrad")); }

    /** Aufrufen, wenn jemand per /msg das richtige Wort schreibt. */
    public static void join(String name) {
        if (!NAMES.contains(name)) NAMES.add(name);
    }

    private void spin() {
        if (spinStart >= 0 || names.isEmpty()) return;
        int w = ThreadLocalRandom.current().nextInt(names.size());
        double part = TAU / names.size();
        double target = -Math.PI / 2 - (w + ThreadLocalRandom.current().nextDouble(0.15, 0.85)) * part;
        from = rot;
        to = from + 6 * TAU + ((target - from) % TAU + TAU) % TAU;
        pending = names.get(w);
        winner = null;
        spinStart = Util.getMeasuringTimeMs();
    }

    private void update() {
        long now = Util.getMeasuringTimeMs();
        if (spinStart >= 0) {
            double p = Math.min(1, (now - spinStart) / SPIN_MS);
            rot = from + (to - from) * (1 - Math.pow(1 - p, 3));
            if (p >= 1) { spinStart = -1; winner = pending; }
        } else {
            names = List.copyOf(NAMES); // während des Drehens eingefroren
            if (winner == null) rot += (now - last) / 1000.0 * 0.25; // langsames Drehen
        }
        last = now;
    }

    private void wheel(DrawContext c, int cx, int cy) {
        int s = (int) MinecraftClient.getInstance().getWindow().getScaleFactor();
        int r = R * s, n = Math.max(1, names.size());
        c.getMatrices().pushMatrix();
        c.getMatrices().scale(1f / s, 1f / s);
        for (int dy = -r; dy < r; dy++) {
            double yy = dy + 0.5, halfExact = Math.sqrt(r * r - yy * yy);
            int half = (int) halfExact, start = -half, current = -1;
            for (int dx = -half; dx <= half; dx++) {
                int sec = -1;
                if (dx < half) {
                    double a = ((Math.atan2(yy, dx + 0.5) - rot) % TAU + TAU) % TAU;
                    sec = Math.min(n - 1, (int) (a / TAU * n));
                }
                if (sec != current) {
                    if (current >= 0) {
                        int color = COLORS[current % COLORS.length];
                        if (n > 1 && current == n - 1 && current % COLORS.length == 0) color = COLORS[2];
                        c.fill(cx * s + start, cy * s + dy, cx * s + dx, cy * s + dy + 1, Design.c(color));
                    }
                    start = dx;
                    current = sec;
                }
            }
            int soft = (int) ((halfExact - half) * 255) << 24 | 0x8ED8FF; // geglätteter Rand
            c.fill(cx * s - half - 1, cy * s + dy, cx * s - half, cy * s + dy + 1, soft);
            c.fill(cx * s + half, cy * s + dy, cx * s + half + 1, cy * s + dy + 1, soft);
        }
        c.getMatrices().popMatrix();

        for (int i = 0; i < names.size(); i++) {
            c.getMatrices().pushMatrix();
            c.getMatrices().translate(cx, cy);
            c.getMatrices().rotate((float) (rot + (i + 0.5) * TAU / n));
            float size = n <= 14 ? 1f : 14f / n;
            c.getMatrices().translate(24, 0);
            c.getMatrices().scale(size, size);
            String name = names.get(i);
            Ui.text(c, name.length() > 12 ? name.substring(0, 11) + "…" : name, 0, -4, Ui.WHITE);
            c.getMatrices().popMatrix();
        }
        Rounded.fill(c, cx - 13, cy - 13, 26, 26, 13, 0xFF10243F);
        for (int i = 0; i < 12; i++) // Zeiger oben
            Rounded.fill(c, cx - (12 - i) / 2 - 1, cy - R - 5 + i, 12 - i + 2, 1, 0, 0xFFFFD45A);
    }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        update();
        int x = (width - Ui.W) / 2, y = (height - Ui.H) / 2;
        Ui.window(c, width, height, x, y, 276);
        wheel(c, x + 120, y + 122);

        Ui.center(c, "Teilnehmer: " + names.size(), x + 316, y + 46, Ui.GRAY);
        Rounded.gradient(c, x + 244, y + 64, 144, 64, 10, 0xE6414391, 0xE6262A66);
        Ui.center(c, "Gewinner", x + 316, y + 78, 0xFF8ED8FF);
        String shown = names.isEmpty() ? "Noch niemand dabei" : spinStart >= 0 ? "Dreht …" : winner == null ? "?" : winner;
        Ui.center(c, shown, x + 316, y + 102, winner == null ? Ui.WHITE : 0xFFFFD45A);
        Ui.button(c, "Auslosen", x + 252, y + 144, 128, 24, spinStart >= 0 || names.isEmpty() ? 0xFF4C6F9E : 0xFF2FA8E8);
        Ui.button(c, "Zurück", x + 284, y + 212, 64, 15, 0xFF414391);
        super.render(c, mx, my, delta);
    }

    @Override
    public boolean mouseClicked(Click k, boolean doubled) {
        double x = k.x() - (width - Ui.W) / 2, y = k.y() - (height - Ui.H) / 2;
        if (k.button() == 0 && Ui.in(x, y, 252, 144, 128, 24)) { spin(); return true; }
        if (k.button() == 0 && Ui.in(x, y, 284, 212, 64, 15)) { client.setScreen(new GiveawayScreen()); return true; }
        return super.mouseClicked(k, doubled);
    }

    @Override
    public boolean shouldPause() { return false; }
}
