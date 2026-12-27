package de.aaron.auktions;

import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Einmal im ClientModInitializer aufrufen: GambleLogik.register(); */
public final class GambleLogik {
    public static final class Stat { public long gewonnen, verloren; public int w, l; }
    record Zahlung(String name, long betrag, String stand) {}

    public static boolean an = false;
    public static final Map<String, Stat> STATS = new HashMap<>();
    static final List<Zahlung> OFFEN = new ArrayList<>(), LETZTE = new ArrayList<>();

    // ANPASSEN an die echte WindSMP-Zahlungsnachricht! Die ganze Zeile muss passen.
    private static final String NAME = "(?<name>\\.?\\w{3,16})";
    private static final String GELD = "\\$? ?(?<betrag>[\\d.,]+[kKmMbB]?) ?\\$?";
    private static final String TAG = "(?:\\[[^\\]]{1,20}\\] ?)?"; // z. B. [Money]
    private static final Pattern[] ZAHLUNG = {
        Pattern.compile(TAG + NAME + " (?:hat dir|paid you|sent you) " + GELD + "(?: (?:gezahlt|gesendet|überwiesen|gegeben))?[.!]?"),
        Pattern.compile(TAG + "(?:Du hast|You (?:have )?received) " + GELD + " (?:von|from) " + NAME + "(?: (?:erhalten|bekommen))?[.!]?")
    };

    private GambleLogik() {}

    static long betrag(String s) {
        long f = 1;
        char e = Character.toLowerCase(s.charAt(s.length() - 1));
        if (e == 'k') f = 1_000; else if (e == 'm') f = 1_000_000; else if (e == 'b') f = 1_000_000_000;
        if (f > 1) s = s.substring(0, s.length() - 1);
        else if (s.matches("\\d{1,3}([.,]\\d{3})+")) s = s.replaceAll("[.,]", "");
        try { return (long) (Double.parseDouble(s.replace(',', '.')) * f); }
        catch (NumberFormatException ex) { return 0; }
    }

    public static void register() {
        laden();
        // Nur Systemnachrichten: Spieler-Chat kann so keine Zahlung vortäuschen
        ClientReceiveMessageEvents.GAME.register((msg, overlay) -> {
            if (!an || overlay) return;
            for (Pattern muster : ZAHLUNG) {
                Matcher m = muster.matcher(msg.getString().trim());
                if (m.matches() && betrag(m.group("betrag")) > 0) {
                    OFFEN.add(new Zahlung(m.group("name"), betrag(m.group("betrag")), "?"));
                    break;
                }
            }
        });
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, access) -> {
            for (String befehl : new String[]{"win", "lose"}) {
                boolean win = befehl.equals("win");
                dispatcher.register(ClientCommandManager.literal(befehl)
                        .executes(c -> entscheiden(win, null))
                        .then(ClientCommandManager.argument("name", StringArgumentType.greedyString())
                                .executes(c -> entscheiden(win, StringArgumentType.getString(c, "name")))));
            }
        });
        HudElementRegistry.addLast(Identifier.of("aaronsauktions", "gamble"), (ctx, ticks) -> hud(ctx));
    }

    /** win: Spieler bekommt das Doppelte zurück. lose: du behältst den Einsatz. */
    private static int entscheiden(boolean win, String name) {
        var player = MinecraftClient.getInstance().player;
        Zahlung z = OFFEN.stream().filter(o -> name == null || o.name().equalsIgnoreCase(name.trim()))
                .findFirst().orElse(null);
        if (player == null || z == null) {
            if (player != null) player.sendMessage(Text.literal("Keine offene Zahlung."), false);
            return 0;
        }
        OFFEN.remove(z);
        Stat s = STATS.computeIfAbsent(z.name(), k -> new Stat());
        if (win) {
            player.networkHandler.sendChatCommand("pay " + z.name() + " " + z.betrag() * 2);
            s.gewonnen += z.betrag();
            s.w++;
        } else {
            s.verloren += z.betrag();
            s.l++;
        }
        LETZTE.add(0, new Zahlung(z.name(), z.betrag(), win ? "W" : "L"));
        if (LETZTE.size() > 4) LETZTE.remove(4);
        speichern();
        return 1;
    }

    /** Dein Gewinn (+) oder Verlust (-). */
    public static long up() { return STATS.values().stream().mapToLong(s -> s.verloren - s.gewonnen).sum(); }
    public static int w() { return STATS.values().stream().mapToInt(s -> s.w).sum(); }
    public static int l() { return STATS.values().stream().mapToInt(s -> s.l).sum(); }
    public static String geld(long v) { return (v < 0 ? "-$" : "+$") + String.format(Locale.GERMANY, "%,d", Math.abs(v)); }

    private static void hud(DrawContext c) {
        var mc = MinecraftClient.getInstance();
        if (!an || mc.options.hudHidden) return;
        List<Zahlung> zeilen = new ArrayList<>(OFFEN.subList(0, Math.min(3, OFFEN.size())));
        zeilen.addAll(LETZTE.subList(0, Math.min(3, LETZTE.size())));
        int x = c.getScaledWindowWidth() / 2;
        if (!OFFEN.isEmpty()) zeilen.remove(0); // steht schon groß oben
        int h = 46 + zeilen.size() * 11;
        Rounded.fill(c, x - 90, 4, 180, h, 9, 0xC010243F);
        String oben = OFFEN.isEmpty() ? "Warte auf Zahlung …" : text(OFFEN.get(0));
        c.getMatrices().pushMatrix();
        c.getMatrices().translate(x, 9);
        c.getMatrices().scale(1.3f, 1.3f);
        Ui.center(c, oben, 0, 0, 0xFFFFD45A);
        c.getMatrices().popMatrix();
        Ui.center(c, "Up " + geld(up()), x, 23, up() < 0 ? 0xFFFF7A7A : 0xFF7CF58A);
        Ui.center(c, "W " + w() + "   |   L " + l(), x, 35, Ui.WHITE);
        for (int i = 0; i < zeilen.size(); i++) {
            Zahlung z = zeilen.get(i);
            int farbe = z.stand().equals("W") ? 0xFFFF7A7A : z.stand().equals("L") ? 0xFF7CF58A : 0xFFFFD45A;
            Ui.center(c, text(z), x, 48 + i * 11, farbe);
        }
    }

    private static String text(Zahlung z) {
        return z.name() + "  $" + String.format(Locale.GERMANY, "%,d", z.betrag());
    }

    public static void zuruecksetzen() { STATS.clear(); LETZTE.clear(); speichern(); } // offene bleiben

    private static Path datei() { return FabricLoader.getInstance().getConfigDir().resolve("aaron_gamble.txt"); }
    private static void speichern() {
        StringBuilder sb = new StringBuilder();
        STATS.forEach((n, s) -> sb.append(n + " " + s.gewonnen + " " + s.verloren + " " + s.w + " " + s.l + "\n"));
        try { Files.writeString(datei(), sb); } catch (IOException ignored) {}
    }
    private static void laden() {
        try {
            for (String zeile : Files.readAllLines(datei())) {
                String[] p = zeile.split(" ");
                Stat s = new Stat();
                s.gewonnen = Long.parseLong(p[1]); s.verloren = Long.parseLong(p[2]);
                s.w = Integer.parseInt(p[3]); s.l = Integer.parseInt(p[4]);
                STATS.put(p[0], s);
            }
        } catch (IOException | RuntimeException ignored) {}
    }
}
