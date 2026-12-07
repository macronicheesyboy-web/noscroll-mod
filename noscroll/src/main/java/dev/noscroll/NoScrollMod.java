package dev.noscroll;

import dev.noscroll.mixin.MinecraftClientAccessor;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class NoScrollMod implements ClientModInitializer {
    public static final String MOD_ID = "noscroll";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static int counter = 0;
    private static int lastDir = 0;
    private static boolean openWasDown = false;
    private static boolean toggleWasDown = false;

    @Override
    public void onInitializeClient() {
        NoScrollConfig.load();
        ClientTickEvents.END_CLIENT_TICK.register(NoScrollMod::tick);
        LOGGER.info("No Scroll loaded (Shift+P opens the menu)");
    }

    private static boolean down(long w, int key) {
        return key >= 0 && GLFW.glfwGetKey(w, key) == GLFW.GLFW_PRESS;
    }

    private static void tick(MinecraftClient client) {
        long w = client.getWindow().getHandle();
        NoScrollConfig cfg = NoScrollConfig.INSTANCE;

        // Shift + P opens the config menu
        boolean shift = down(w, GLFW.GLFW_KEY_LEFT_SHIFT) || down(w, GLFW.GLFW_KEY_RIGHT_SHIFT);
        boolean open = shift && down(w, GLFW.GLFW_KEY_P);
        if (open && !openWasDown && client.currentScreen == null) {
            client.setScreen(new NoScrollConfigScreen(null));
        }
        openWasDown = open;

        // Toggle keybind (only while no screen is open)
        boolean tg = client.currentScreen == null && down(w, cfg.toggleKey);
        if (tg && !toggleWasDown) {
            cfg.enabled = !cfg.enabled;
            NoScrollConfig.save();
            client.inGameHud.setOverlayMessage(Text.literal("Scroll Click: " + (cfg.enabled ? "Enabled" : "Disabled")), false);
        }
        toggleWasDown = tg;
    }

    /** @return true if the scroll event should be cancelled (not reach the hotbar). */
    public static boolean handleScroll(MinecraftClient client, double vertical) {
        NoScrollConfig cfg = NoScrollConfig.INSTANCE;
        if (!cfg.enabled || vertical == 0) return false;
        if (client.player == null || client.currentScreen != null || !client.mouse.isCursorLocked()) return false;

        int dir = vertical > 0 ? 1 : -1; // 1 = up, -1 = down
        if (cfg.mode == NoScrollConfig.ClickMode.DUAL && dir != lastDir) counter = 0;
        lastDir = dir;

        counter++;
        if (counter >= cfg.scrollsPerClick) {
            counter = 0;
            NoScrollConfig.Action action;
            switch (cfg.mode) {
                case LEFT -> action = NoScrollConfig.Action.ATTACK;
                case RIGHT -> action = NoScrollConfig.Action.USE;
                default -> {
                    NoScrollConfig.Action opposite = cfg.upAction == NoScrollConfig.Action.USE
                            ? NoScrollConfig.Action.ATTACK : NoScrollConfig.Action.USE;
                    action = dir > 0 ? cfg.upAction : opposite;
                }
            }
            MinecraftClientAccessor acc = (MinecraftClientAccessor) client;
            if (action == NoScrollConfig.Action.ATTACK) acc.noscroll$doAttack();
            else acc.noscroll$doItemUse();
        }
        return cfg.cancelHotbarScroll;
    }
}
