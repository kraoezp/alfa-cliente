package me.cliente;

import java.io.*;
import java.nio.file.*;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;

public class Config {
    public static final String[] MODULES = {"FPS", "Ping", "Coordenadas", "CPS", "Teclas", "Armadura", "PvP", "Mira", "Zoom", "Sprint", "Reloj", "Direccion", "Pociones", "Memoria"};
    private static final Properties P = new Properties();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("alfaclient.properties");

    public static boolean on(String m) { return Boolean.parseBoolean(P.getProperty(m, "true")); }

    public static void set(String m, boolean v) {
        P.setProperty(m, String.valueOf(v));
        save();
    }

    public static void toggle(String m) { set(m, !on(m)); }

    public static int pos(String k) { return Integer.parseInt(P.getProperty("pos." + k, "0")); }

    public static void move(String k, int dx, int dy) {
        P.setProperty("pos." + k, String.valueOf(dx));
        P.setProperty("pos." + k + "y", String.valueOf(dy));
    }

    public static void save() {
        try (Writer w = Files.newBufferedWriter(FILE)) { P.store(w, "Alfa Client"); }
        catch (IOException e) { e.printStackTrace(); }
    }

    public static void load() {
        if (!Files.exists(FILE)) return;
        try (Reader r = Files.newBufferedReader(FILE)) { P.load(r); }
        catch (IOException e) { e.printStackTrace(); }
    }
}
