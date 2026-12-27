package de.aaron.auktions;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.Util;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Einmal in deinem ClientModInitializer aufrufen: WerbeLogik.register(); */
public final class WerbeLogik {
    public static final List<String> WOERTER = new ArrayList<>(List.of("twitch", "live auf", "kauft", "im ah", "/ah", "discord.gg"));
    public static int geblockt = 0, sekunden = 300;
    public static String letzte = "", text = "";
    private static long naechste = 0, letzteSendung = -30_000;

    private WerbeLogik() {}

    public static void register() {
        ClientReceiveMessageEvents.ALLOW_GAME.register((msg, overlay) -> overlay || erlaubt(msg.getString()));
        ClientReceiveMessageEvents.ALLOW_CHAT.register((msg, signed, sender, params, time) -> erlaubt(msg.getString()));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (!AuktionScreen.ON[4] || client.player == null || text.isBlank()) { naechste = 0; return; }
            long now = Util.getMeasuringTimeMs();
            if (naechste == 0) naechste = now + sekunden * 1000L;
            if (now >= naechste) senden();
        });
    }

    private static boolean erlaubt(String zeile) {
        var player = MinecraftClient.getInstance().player;
        if (!AuktionScreen.ON[3] || player == null) return true;
        String klein = zeile.toLowerCase(Locale.ROOT);
        // Eigene Nachrichten und Zahlungen nie blocken
        if (klein.contains(player.getName().getString().toLowerCase(Locale.ROOT))) return true;
        for (String wort : WOERTER)
            if (klein.contains(wort)) { geblockt++; letzte = zeile; return false; }
        return true;
    }

    /** Sendet die Werbung, höchstens alle 30 Sekunden. */
    public static void senden() {
        var player = MinecraftClient.getInstance().player;
        long now = Util.getMeasuringTimeMs();
        if (player == null || text.isBlank() || now - letzteSendung < 30_000) return;
        if (text.startsWith("/")) player.networkHandler.sendChatCommand(text.substring(1));
        else player.networkHandler.sendChatMessage(text);
        letzteSendung = now;
        naechste = now + sekunden * 1000L;
    }

    public static void neuPlanen() { naechste = 0; }

    /** Sekunden bis zur nächsten Sendung, -1 wenn nichts geplant ist. */
    public static long rest() {
        return naechste == 0 ? -1 : Math.max(0, (naechste - Util.getMeasuringTimeMs()) / 1000);
    }
}
