package dev.smoothbridge;

import java.io.IOException;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.client.settings.KeyBinding;
import org.lwjgl.input.Keyboard;

public class BridgeGui extends GuiScreen {
    private final AutoBridge bridge;
    private final BridgeConfig config;
    private final KeyBinding toggle;
    private boolean listening;

    public BridgeGui(AutoBridge bridge, BridgeConfig config, KeyBinding toggle) {
        this.bridge = bridge;
        this.config = config;
        this.toggle = toggle;
    }

    @Override
    public void initGui() {
        buttonList.clear();
        int x = width / 2 - 90, y = height / 2 - 55;
        for (int i = 0; i < 3; i++) buttonList.add(new GuiButton(i, x, y + i * 24, 180, 20, ""));
        refresh();
    }

    private void refresh() {
        buttonList.get(0).displayString = "AutoBridge: " + (bridge.isEnabled() ? "§aEnable" : "§cDisable");
        buttonList.get(1).displayString = "Бинд: " + (listening ? "§eнажмите клавишу..."
                : GameSettings.getKeyDisplayString(toggle.getKeyCode()));
        buttonList.get(2).displayString = "Автовыбор блоков: " + (config.isAutoSelect() ? "§aВкл" : "§cВыкл");
    }

    @Override
    protected void actionPerformed(GuiButton button) throws IOException {
        if (button.id == 0) bridge.setEnabled(!bridge.isEnabled());
        if (button.id == 1) listening = true;
        if (button.id == 2) config.toggleAutoSelect();
        refresh();
    }

    private void bind(int code) {
        mc.gameSettings.setOptionKeyBinding(toggle, code);
        KeyBinding.resetKeyBindingArrayAndHash();
        listening = false;
        refresh();
    }

    @Override
    protected void keyTyped(char c, int code) throws IOException {
        if (!listening) super.keyTyped(c, code);
        else if (code == Keyboard.KEY_ESCAPE) bind(Keyboard.KEY_NONE);
        else bind(code != 0 ? code : c + 256);
    }

    @Override
    protected void mouseClicked(int x, int y, int button) throws IOException {
        if (listening) bind(button - 100);
        else super.mouseClicked(x, y, button);
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        int cx = width / 2, top = height / 2 - 80;
        drawRect(cx - 102, top, cx + 102, top + 160, 0xD0101418);
        drawRect(cx - 102, top, cx + 102, top + 2, 0xFF33B5E5);
        drawCenteredString(fontRendererObj, "Smooth Bridge", cx, top + 10, 0x33B5E5);
        drawCenteredString(fontRendererObj, "Текущий слот: " + (mc.thePlayer.inventory.currentItem + 1),
                cx, top + 126, 0xFFFFFF);
        drawCenteredString(fontRendererObj, "Блоков в хотбаре: " + BlockInventory.count(mc.thePlayer.inventory),
                cx, top + 140, 0xFFFFFF);
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    @Override
    public boolean doesGuiPauseGame() { return false; }
}
