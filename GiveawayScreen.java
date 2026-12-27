package de.aaron.auktions;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import net.minecraft.item.ItemStack;

public class GiveawayScreen extends Screen {
    private static final int[] QUICK = {1, 5, 10, 30};
    private static final int[][] FIELD = {{284, 85, 100}, {250, 107, 40}, {316, 107, 40}};
    private static final String[] value = {"GEWINN", "10", "0"}; // Wort, Min, Sek
    private static boolean wheel = true;
    private int focus = -1;
    private ItemStack item = ItemStack.EMPTY;

    public GiveawayScreen() { super(Text.literal("Neues Giveaway")); }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        int x = (width - Ui.W) / 2, y = (height - Ui.H) / 2;
        Ui.window(c, width, height, x, y, 160);
        Ui.center(c, "Neues Giveaway", x + 200, y + 36, Ui.WHITE);

        Rounded.gradient(c, x + 8, y + 50, 384, 24, 9, 0xD92FA9C4, 0xD9217C9E);
        Ui.text(c, "Item", x + 16, y + 58, Ui.WHITE);
        Ui.text(c, item.isEmpty() ? "noch keins gewählt" : item.getCount() + "x " + item.getName().getString(), x + 50, y + 58, Ui.GRAY);
        Ui.button(c, "Item wählen", x + 284, y + 53, 100, 18, 0xFF5A6FD0);

        Rounded.gradient(c, x + 8, y + 80, 384, 96, 10, 0xCC3568B8, 0xCC2C3276);
        String[] labels = {"Wort", "Zeit", "Schnellwahl", "Auslosung"};
        for (int i = 0; i < 4; i++) Ui.text(c, labels[i], x + 16, y + 90 + i * 22, Ui.WHITE);
        for (int i = 0; i < 3; i++) {
            int fx = x + FIELD[i][0], fy = y + FIELD[i][1], fw = FIELD[i][2];
            if (focus == i) Rounded.fill(c, fx - 1, fy - 1, fw + 2, 19, 8, 0xFF8ED8FF);
            Rounded.fill(c, fx, fy, fw, 17, 7, 0xFF0C1C31);
            Ui.text(c, value[i] + (focus == i ? "_" : ""), fx + 6, fy + 5, Ui.WHITE);
        }
        Ui.text(c, "Min", x + 294, y + 112, Ui.GRAY);
        Ui.text(c, "Sek", x + 360, y + 112, Ui.GRAY);
        for (int i = 0; i < 4; i++)
            Ui.button(c, QUICK[i] + " Min", x + 223 + i * 41, y + 129, 38, 17, 0xFF3BA0E3);
        Ui.button(c, "Normal", x + 252, y + 151, 64, 17, wheel ? 0xFF4C6F9E : 0xFF2FA8E8);
        Ui.button(c, "Glücksrad", x + 320, y + 151, 64, 17, wheel ? 0xFF2FA8E8 : 0xFF4C6F9E);

        Ui.center(c, "Teilnehmer: " + GluecksradScreen.NAMES.size(), x + 200, y + 192, Ui.GRAY);
        Ui.button(c, "Start", x + 8, y + 214, 96, 15, 0xFF2FA8E8);
        Ui.button(c, "Menü", x + 262, y + 214, 60, 15, 0xFF4C6F9E);
        Ui.button(c, "Schließen", x + 328, y + 214, 64, 15, 0xFF414391);
        super.render(c, mx, my, delta);
    }

    @Override
    public boolean mouseClicked(Click k, boolean doubled) {
        if (k.button() != 0) return super.mouseClicked(k, doubled);
        double x = k.x() - (width - Ui.W) / 2, y = k.y() - (height - Ui.H) / 2;
        focus = -1;
        for (int i = 0; i < 3; i++)
            if (Ui.in(x, y, FIELD[i][0], FIELD[i][1], FIELD[i][2], 17)) focus = i;
        for (int i = 0; i < 4; i++)
            if (Ui.in(x, y, 223 + i * 41, 129, 38, 17)) { value[1] = "" + QUICK[i]; value[2] = "0"; }
        if (Ui.in(x, y, 252, 151, 64, 17)) wheel = false;
        if (Ui.in(x, y, 320, 151, 64, 17)) wheel = true;
        if (Ui.in(x, y, 284, 53, 100, 18)) client.setScreen(new ItemWahlScreen(this, true, s -> item = s));
        if (Ui.in(x, y, 8, 214, 96, 15)) {
            // TODO: hier dein Giveaway starten (Wort = value[0], Zeit = value[1], value[2])
            if (wheel) client.setScreen(new GluecksradScreen());
        }
        if (Ui.in(x, y, 262, 214, 60, 15)) client.setScreen(new AuktionScreen());
        if (Ui.in(x, y, 328, 214, 64, 15)) close();
        return true;
    }

    @Override
    public boolean charTyped(CharInput in) {
        String s = in.asString();
        if (focus == 0 && value[0].length() < 16 && !s.equals(" ")) value[0] += s;
        if (focus > 0 && "0123456789".contains(s) && value[focus].length() < 4) value[focus] += s;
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
