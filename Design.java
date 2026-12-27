package de.aaron.auktions;

import java.awt.Color;

/** Färbt alle Blautöne passend zum gewählten Design um. */
public final class Design {
    private Design() {}
    public static final String[] NAMEN = {"Schnee", "Hölle", "Weltraum", "Unterwasser"};

    private static java.nio.file.Path datei() {
        return net.fabricmc.loader.api.FabricLoader.getInstance().getConfigDir().resolve("aaron_design.txt");
    }
    /** Auswahl merken, damit sie nach einem Neustart bleibt. */
    public static void speichern() {
        try { java.nio.file.Files.writeString(datei(), "" + AuktionScreen.theme); } catch (java.io.IOException ignored) {}
    }
    public static int laden() {
        try { return Math.floorMod(Integer.parseInt(java.nio.file.Files.readString(datei()).trim()), 4); }
        catch (java.io.IOException | NumberFormatException e) { return 0; }
    }

    public static int c(int argb) {
        int d = AuktionScreen.theme;
        if (d == 0) return argb;
        float[] h = Color.RGBtoHSB(argb >> 16 & 255, argb >> 8 & 255, argb & 255, null);
        if (h[0] < 0.45f || h[0] > 0.75f || h[1] < 0.05f) return argb;
        float t = Math.min(1, (h[0] - 0.45f) / 0.25f), hue, sat = h[1], val = h[2];
        if (d == 1) { hue = (1.06f - 0.07f * t) % 1; sat = Math.min(1, sat * 1.2f); val *= val > 0.8f ? 1f : 0.55f; }
        else if (d == 2) { hue = 0.70f + 0.04f * t; sat *= 0.8f; val *= val > 0.8f ? 1f : 0.45f; }
        else { hue = 0.52f + 0.07f * t; val *= val > 0.8f ? 1f : 0.75f; }
        if ((argb >>> 24) > 0x80 && val < 0.8f) argb = (argb & 0xFFFFFF) | 0xC0000000; // Hintergrund scheint durch
        return (argb & 0xFF000000) | (Color.HSBtoRGB(hue, sat, val) & 0xFFFFFF);
    }

    public static String logo() { return "textures/gui/logo" + (AuktionScreen.theme == 0 ? "" : "_" + AuktionScreen.theme) + ".png"; }
}
