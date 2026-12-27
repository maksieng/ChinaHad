package dev.smoothbridge;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;

@Mod(modid = "smoothbridge", name = "Smooth Bridge", version = "1.0.0",
        clientSideOnly = true, acceptedMinecraftVersions = "[1.8.9]")
public class SmoothBridgeMod {
    private BridgeConfig config;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        config = new BridgeConfig(event.getSuggestedConfigurationFile());
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        KeyHandler keys = new KeyHandler(new AutoBridge(config), config);
        keys.register();
        MinecraftForge.EVENT_BUS.register(keys);
    }
}
