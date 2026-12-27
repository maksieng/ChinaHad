package dev.smoothbridge;

import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.input.Keyboard;

public class KeyHandler {
    private final KeyBinding toggle = new KeyBinding("Вкл/выкл AutoBridge", Keyboard.KEY_B, "Smooth Bridge");
    private final KeyBinding menu = new KeyBinding("Меню Smooth Bridge", Keyboard.KEY_RSHIFT, "Smooth Bridge");
    private final AutoBridge bridge;
    private final BridgeConfig config;

    public KeyHandler(AutoBridge bridge, BridgeConfig config) {
        this.bridge = bridge;
        this.config = config;
    }

    public void register() {
        ClientRegistry.registerKeyBinding(toggle);
        ClientRegistry.registerKeyBinding(menu);
    }

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.theWorld == null) {
            bridge.setEnabled(false);
            return;
        }
        while (toggle.isPressed()) {
            bridge.setEnabled(!bridge.isEnabled());
            bridge.message(bridge.isEnabled() ? "§aвключён" : "§cвыключен");
        }
        while (menu.isPressed()) mc.displayGuiScreen(new BridgeGui(bridge, config, toggle));
        bridge.tick(mc);
    }
}
