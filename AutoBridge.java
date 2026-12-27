package dev.smoothbridge;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.MathHelper;

public class AutoBridge {
    private static final int DELAY_TICKS = 3; // пауза после блока, 20 тиков = 1 секунда

    private final BridgeConfig config;
    private final BlockPlacer placer = new BlockPlacer();
    private boolean enabled;
    private int bridgeY;
    private int cooldown;

    public AutoBridge(BridgeConfig config) { this.config = config; }

    public boolean isEnabled() { return enabled; }

    public void setEnabled(boolean value) {
        if (value && !enabled) bridgeY = Integer.MIN_VALUE;
        enabled = value;
    }

    public void message(String text) {
        EntityPlayerSP player = Minecraft.getMinecraft().thePlayer;
        if (player != null) player.addChatMessage(new ChatComponentText("§b[Smooth Bridge] §r" + text));
    }

    public void tick(Minecraft mc) {
        EntityPlayerSP p = mc.thePlayer;
        if (!enabled || mc.currentScreen != null) return;
        if (!mc.isSingleplayer()) {
            enabled = false;
            message("§cработает только в одиночном мире");
            return;
        }
        if (p.isSpectator() || !p.capabilities.allowEdit || p.capabilities.isFlying
                || p.isRiding() || p.isUsingItem()) return;

        int below = MathHelper.floor_double(p.posY - 0.5D);
        if (p.onGround || bridgeY == Integer.MIN_VALUE || below < bridgeY) bridgeY = below;

        if (config.isAutoSelect() && BlockInventory.count(p.inventory) == 0) {
            enabled = false;
            message("§cблоки закончились, выключен");
            return;
        }

        if (cooldown > 0) {
            cooldown--;
            return;
        }
        BlockPos target = new BlockPos(MathHelper.floor_double(p.posX), bridgeY,
                MathHelper.floor_double(p.posZ));
        boolean wasAir = mc.theWorld.isAirBlock(target);
        placer.place(mc, target, config.isAutoSelect());
        if (wasAir && !mc.theWorld.isAirBlock(target)) cooldown = DELAY_TICKS;
    }
}
