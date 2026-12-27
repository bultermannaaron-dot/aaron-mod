package de.aaron.auktions;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import java.util.function.Consumer;

public class ItemWahlScreen extends Screen {
    private static final int W = 226, H = 140;
    private final Screen parent;
    private final Consumer<ItemStack> result;

    public ItemWahlScreen(Screen parent, boolean giveaway, Consumer<ItemStack> result) {
        super(Text.literal("Item wählen"));
        this.parent = parent;
        this.result = result;
    }

    // Inventar: 9-35 oben, Hotbar 0-8 unten
    private static int slotX(int i) { return 10 + (i % 9) * 23; }
    private static int slotY(int i) { return i < 9 ? 84 : 10 + (i / 9 - 1) * 23; }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        int x = (width - W) / 2, y = (height - H) / 2;
        int[] th = AuktionScreen.C[AuktionScreen.theme];
        Snow.render(c, 0, 0, width, height, 90);
        Rounded.fill(c, x - 1, y - 1, W + 2, H + 2, 13, th[3]);
        Rounded.gradient(c, x, y, W, H, 12, th[0], th[1], th[2]);
        Snow.render(c, x, y, W, H, 25);

        ItemStack hovered = ItemStack.EMPTY;
        for (int i = 0; i < 36; i++) {
            int sx = x + slotX(i), sy = y + slotY(i);
            boolean over = Ui.in(mx, my, sx, sy, 22, 22);
            Rounded.fill(c, sx, sy, 22, 22, 6, over ? 0xFF4C8FE0 : 0xD90C1C31);
            ItemStack stack = client.player.getInventory().getStack(i);
            c.drawItem(stack, sx + 3, sy + 3); // Items behalten ihre Farben
            c.drawStackOverlay(textRenderer, stack, sx + 3, sy + 3);
            if (over) hovered = stack;
        }
        Ui.button(c, "Zurück", x + 73, y + 114, 80, 17, 0xFF5A6FD0);
        if (!hovered.isEmpty()) c.drawItemTooltip(textRenderer, hovered, mx, my);
        super.render(c, mx, my, delta);
    }

    @Override
    public boolean mouseClicked(Click k, boolean doubled) {
        if (k.button() != 0) return super.mouseClicked(k, doubled);
        double x = k.x() - (width - W) / 2, y = k.y() - (height - H) / 2;
        for (int i = 0; i < 36; i++) {
            ItemStack stack = client.player.getInventory().getStack(i);
            if (!stack.isEmpty() && Ui.in(x, y, slotX(i), slotY(i), 22, 22)) {
                result.accept(stack.copy());
                client.setScreen(parent);
                return true;
            }
        }
        if (Ui.in(x, y, 73, 114, 80, 17)) client.setScreen(parent);
        return true;
    }

    @Override
    public void close() { client.setScreen(parent); }

    @Override
    public boolean shouldPause() { return false; }
}
