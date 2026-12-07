package dev.noscroll;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class NoScrollConfig {
    public enum ClickMode { LEFT, RIGHT, DUAL }
    public enum Action { ATTACK, USE }

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path PATH = FabricLoader.getInstance().getConfigDir().resolve("noscroll.json");

    public boolean enabled = true;
    public ClickMode mode = ClickMode.DUAL;
    /** DUAL mode: what scrolling UP does. Scrolling down does the opposite. */
    public Action upAction = Action.USE;
    /** Scroll notches needed per click (1 = every notch clicks). */
    public int scrollsPerClick = 1;
    public boolean cancelHotbarScroll = true;
    /** GLFW key code for the on/off toggle, -1 = unbound. */
    public int toggleKey = -1;

    public static NoScrollConfig INSTANCE = new NoScrollConfig();

    public static void load() {
        try {
            if (Files.exists(PATH)) {
                NoScrollConfig c = GSON.fromJson(Files.readString(PATH), NoScrollConfig.class);
                if (c != null) INSTANCE = c;
            }
        } catch (Exception e) {
            NoScrollMod.LOGGER.error("Failed to load config, using defaults", e);
        }
        INSTANCE.scrollsPerClick = Math.max(1, Math.min(20, INSTANCE.scrollsPerClick));
        if (INSTANCE.mode == null) INSTANCE.mode = ClickMode.DUAL;
        if (INSTANCE.upAction == null) INSTANCE.upAction = Action.USE;
        save();
    }

    public static void save() {
        try {
            Files.writeString(PATH, GSON.toJson(INSTANCE));
        } catch (IOException e) {
            NoScrollMod.LOGGER.error("Failed to save config", e);
        }
    }
}
