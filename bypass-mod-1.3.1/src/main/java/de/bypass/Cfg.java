package de.bypass;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

import net.fabricmc.loader.api.FabricLoader;

/** Einstellungen aus config/bypass_mod.properties (wird beim ersten Start angelegt). */
public final class Cfg {
    public static int topY = 80;          // Oberkante der roten Saeule
    public static int bottomY = -8;       // Unterkante = Anfang der Deepslate-Schicht
    public static int airFrom = -60;      // Air Bypass: von dieser Hoehe ...
    public static int airTo = -9;         // ... bis zu dieser Hoehe wird nach Hohlraeumen gesucht
    public static int airMin = 40;        // mindestens so viele Luftbloecke im Bereich
    public static int airMax = 2500;      // hoechstens so viele (riesige Hoehlen ausblenden)
    public static int maxMarks = 12;      // so viele Air-Chunks maximal anzeigen (die staerksten)
    public static double freecamSpeed = 12; // Freecam-Tempo (Bloecke pro Sekunde)
    public static double swingFactor = 2.5; // Slow Swing: 1 = normal, 2.5 = 2,5x so langsam
    public static boolean strict = true;   // keine Fake-Basen: Air-Chunks brauchen Baubloecke, Spieler muessen echt sein
    public static int proofMin = 2;        // so viele Baubloecke (Kisten, Fackeln, Holz ...) mindestens
    public static boolean fill = true;     // Chunk gefuellt (halbtransparent) statt nur Linien
    public static int fillAlpha = 56;      // Deckkraft der Fuellung 0-255
    public static int playerColor = 0xFF3B3B; // Player Bypass (rot)
    public static int airColor = 0x3CE05A;    // Air Bypass (gruen)
    public static boolean swingOn = true;
    public static boolean playerOn = true;
    public static boolean airOn = true;

    static void load() {
        Path p = FabricLoader.getInstance().getConfigDir().resolve("bypass_mod.properties");
        Properties pr = new Properties();
        try {
            if (Files.exists(p)) {
                try (var in = Files.newInputStream(p)) {
                    pr.load(in);
                }
            } else {
                pr.setProperty("topY", String.valueOf(topY));
                pr.setProperty("bottomY", String.valueOf(bottomY));
                pr.setProperty("airFrom", String.valueOf(airFrom));
                pr.setProperty("airTo", String.valueOf(airTo));
                pr.setProperty("airMin", String.valueOf(airMin));
                pr.setProperty("airMax", String.valueOf(airMax));
                pr.setProperty("maxMarks", String.valueOf(maxMarks));
                pr.setProperty("strict", String.valueOf(strict));
                pr.setProperty("proofMin", String.valueOf(proofMin));
                pr.setProperty("fill", String.valueOf(fill));
                pr.setProperty("fillAlpha", String.valueOf(fillAlpha));
                pr.setProperty("playerColor", "FF3B3B");
                pr.setProperty("airColor", "3CE05A");
                pr.setProperty("freecamSpeed", String.valueOf(freecamSpeed));
                pr.setProperty("swingFactor", String.valueOf(swingFactor));
                try (var out = Files.newOutputStream(p)) {
                    pr.store(out, "Bypass Mod: Hoehen (Y) und Grenzen fuer den Air Bypass");
                }
            }
        } catch (Exception ignored) {
            // Standardwerte
        }
        topY = i(pr, "topY", topY);
        bottomY = i(pr, "bottomY", bottomY);
        airFrom = i(pr, "airFrom", airFrom);
        airTo = i(pr, "airTo", airTo);
        airMin = i(pr, "airMin", airMin);
        airMax = i(pr, "airMax", airMax);
        maxMarks = i(pr, "maxMarks", maxMarks);
        proofMin = i(pr, "proofMin", proofMin);
        fill = Boolean.parseBoolean(pr.getProperty("fill", String.valueOf(fill)).trim());
        fillAlpha = Math.max(8, Math.min(200, i(pr, "fillAlpha", fillAlpha)));
        playerColor = hex(pr, "playerColor", playerColor);
        airColor = hex(pr, "airColor", airColor);
        strict = Boolean.parseBoolean(pr.getProperty("strict", String.valueOf(strict)).trim());
        freecamSpeed = i(pr, "freecamSpeed", (int) freecamSpeed);
        try {
            swingFactor = Double.parseDouble(pr.getProperty("swingFactor", String.valueOf(swingFactor)).trim());
        } catch (NumberFormatException ignored) {
            // Standardwert
        }
        swingFactor = Math.max(1.0, Math.min(6.0, swingFactor));
    }

    private static int hex(Properties p, String k, int d) {
        try {
            return Integer.parseInt(p.getProperty(k, "").trim().replace("#", ""), 16) & 0xFFFFFF;
        } catch (NumberFormatException e) {
            return d;
        }
    }

    private static int i(Properties p, String k, int d) {
        try {
            return Integer.parseInt(p.getProperty(k, String.valueOf(d)).trim());
        } catch (NumberFormatException e) {
            return d;
        }
    }

    private Cfg() {
    }
}
