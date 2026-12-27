package de.aaron.auktions;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;

/** Startpunkt: Rechte Umschalttaste öffnet das Menü. */
public class AaronMod implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        KeyBinding taste = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.aaronsauktions.menu", InputUtil.Type.KEYSYM, 344, KeyBinding.Category.MISC));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (taste.wasPressed()) client.setScreen(new AuktionScreen());
        });
        WerbeLogik.register();
        GambleLogik.register();
    }
}
