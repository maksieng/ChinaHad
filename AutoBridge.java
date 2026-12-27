package dev.smoothbridge;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.MathHelper;

/** Решает, куда нужен блок. Поворот и движение игрока не меняет. */
public class AutoBridge {
    private final BridgeConfig config;
    private final BlockPlacer placer = new BlockPlacer();
    private boolean enabled;
    private int bridgeY;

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
        if (p.isSpectator() || !p.capabilities.allowEdit || p.capabilities.isFlying
                || p.isRiding() || p.isUsingItem()) return;

        // В прыжке держим высоту моста, при падении или спуске опускаем.
        int below = MathHelper.floor_double(p.posY - 0.5D);
        if (p.onGround || bridgeY == Integer.MIN_VALUE || below < bridgeY) bridgeY = below;

        if (config.isAutoSelect() && BlockInventory.count(p.inventory) == 0) {
            enabled = false;
            message("§cблоки закончились, выключен");
            return;
        }

        // Сначала под игроком, затем там, где он окажется в следующем тике.
        fill(mc, p.posX, p.posZ);
        fill(mc, p.posX + (p.posX - p.prevPosX), p.posZ + (p.posZ - p.prevPosZ));
    }

    private void fill(Minecraft mc, double x, double z) {
        BlockPos target = new BlockPos(MathHelper.floor_double(x), bridgeY, MathHelper.floor_double(z));
        placer.place(mc, target, config.isAutoSelect());
    }
}
