package dev.noscroll;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import org.lwjgl.glfw.GLFW;

public class NoScrollConfigScreen extends Screen {
    private final Screen parent;
    private final NoScrollConfig cfg = NoScrollConfig.INSTANCE;

    private ButtonWidget enabledBtn, modeBtn, upBtn, toggleBtn, hotbarBtn;
    private boolean binding = false;

    public NoScrollConfigScreen(Screen parent) {
        super(Text.literal("Scroll Click Configuration"));
        this.parent = parent;
    }

    private Text enabledText() {
        return cfg.enabled ? Text.literal("\u2714 Enabled").formatted(Formatting.GREEN)
                           : Text.literal("\u2716 Disabled").formatted(Formatting.RED);
    }

    private Text modeText() {
        return Text.literal("Click type: " + switch (cfg.mode) {
            case LEFT -> "Left";
            case RIGHT -> "Right";
            case DUAL -> "Dual";
        });
    }

    private Text upText() {
        return Text.literal("Up: " + (cfg.upAction == NoScrollConfig.Action.USE ? "Use" : "Attack")
                + "  |  Down: " + (cfg.upAction == NoScrollConfig.Action.USE ? "Attack" : "Use"));
    }

    private Text hotbarText() {
        return Text.literal("Block hotbar scroll: " + (cfg.cancelHotbarScroll ? "ON" : "OFF"));
    }

    private Text sliderText() {
        int n = cfg.scrollsPerClick;
        return Text.literal("Sensitivity: " + (n == 1 ? "1 scroll = 1 click" : n + " scrolls = 1 click"));
    }

    static String keyName(int key) {
        if (key < 0) return "Unbound";
        switch (key) {
            case GLFW.GLFW_KEY_SPACE: return "Space";
            case GLFW.GLFW_KEY_LEFT_SHIFT: return "Left Shift";
            case GLFW.GLFW_KEY_RIGHT_SHIFT: return "Right Shift";
            case GLFW.GLFW_KEY_LEFT_CONTROL: return "Left Ctrl";
            case GLFW.GLFW_KEY_RIGHT_CONTROL: return "Right Ctrl";
            case GLFW.GLFW_KEY_LEFT_ALT: return "Left Alt";
            case GLFW.GLFW_KEY_RIGHT_ALT: return "Right Alt";
            case GLFW.GLFW_KEY_TAB: return "Tab";
            case GLFW.GLFW_KEY_CAPS_LOCK: return "Caps Lock";
        }
        String n = GLFW.glfwGetKeyName(key, 0);
        if (n != null) return n.toUpperCase();
        if (key >= GLFW.GLFW_KEY_F1 && key <= GLFW.GLFW_KEY_F12) return "F" + (key - GLFW.GLFW_KEY_F1 + 1);
        return "Key " + key;
    }

    private Text toggleText() {
        return binding ? Text.literal("Toggle: > press a key <").formatted(Formatting.YELLOW)
                       : Text.literal("Toggle: " + keyName(cfg.toggleKey));
    }

    private void refresh() {
        enabledBtn.setMessage(enabledText());
        modeBtn.setMessage(modeText());
        upBtn.setMessage(upText());
        upBtn.active = cfg.mode == NoScrollConfig.ClickMode.DUAL;
        toggleBtn.setMessage(toggleText());
        hotbarBtn.setMessage(hotbarText());
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        int y = this.height / 2 - 70;

        enabledBtn = addDrawableChild(ButtonWidget.builder(enabledText(), b -> {
            cfg.enabled = !cfg.enabled;
            refresh();
        }).dimensions(cx - 120, y, 240, 20).build());

        modeBtn = addDrawableChild(ButtonWidget.builder(modeText(), b -> {
            NoScrollConfig.ClickMode[] v = NoScrollConfig.ClickMode.values();
            cfg.mode = v[(cfg.mode.ordinal() + 1) % v.length];
            refresh();
        }).dimensions(cx - 205, y + 30, 200, 20).build());

        upBtn = addDrawableChild(ButtonWidget.builder(upText(), b -> {
            cfg.upAction = cfg.upAction == NoScrollConfig.Action.USE
                    ? NoScrollConfig.Action.ATTACK : NoScrollConfig.Action.USE;
            refresh();
        }).dimensions(cx + 5, y + 30, 200, 20).build());

        addDrawableChild(new SliderWidget(cx - 120, y + 60, 240, 20, sliderText(), (cfg.scrollsPerClick - 1) / 19.0) {
            @Override protected void updateMessage() { setMessage(sliderText()); }
            @Override protected void applyValue() { cfg.scrollsPerClick = 1 + (int) Math.round(this.value * 19); }
        });

        hotbarBtn = addDrawableChild(ButtonWidget.builder(hotbarText(), b -> {
            cfg.cancelHotbarScroll = !cfg.cancelHotbarScroll;
            refresh();
        }).dimensions(cx - 120, y + 90, 240, 20).build());

        toggleBtn = addDrawableChild(ButtonWidget.builder(toggleText(), b -> {
            binding = true;
            refresh();
        }).dimensions(5, this.height - 25, 240, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Back"), b -> close())
                .dimensions(this.width - 125, this.height - 25, 120, 20).build());

        refresh();
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        // Poll keyboard while binding (Backspace/Delete = unbind)
        if (binding && this.client != null) {
            long w = this.client.getWindow().getHandle();
            for (int k = GLFW.GLFW_KEY_SPACE; k <= GLFW.GLFW_KEY_LAST; k++) {
                if (GLFW.glfwGetKey(w, k) == GLFW.GLFW_PRESS) {
                    if (k == GLFW.GLFW_KEY_ESCAPE) continue;
                    cfg.toggleKey = (k == GLFW.GLFW_KEY_BACKSPACE || k == GLFW.GLFW_KEY_DELETE) ? -1 : k;
                    binding = false;
                    refresh();
                    break;
                }
            }
        }
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, this.height / 2 - 95, 0xFFFFFFFF);
        context.drawCenteredTextWithShadow(this.textRenderer,
                Text.literal("Shift+P opens this menu. Backspace while binding = unbind.").formatted(Formatting.GRAY),
                this.width / 2, this.height / 2 + 50, 0xFFAAAAAA);
    }

    @Override
    public void close() {
        NoScrollConfig.save();
        if (this.client != null) this.client.setScreen(parent);
    }

    @Override
    public void removed() {
        NoScrollConfig.save();
    }
}
