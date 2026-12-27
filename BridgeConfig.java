package dev.smoothbridge;

import java.io.File;
import net.minecraftforge.common.config.Configuration;

public class BridgeConfig {
    private final Configuration file;
    private boolean autoSelect;

    public BridgeConfig(File path) {
        file = new Configuration(path);
        file.load();
        autoSelect = file.get("general", "autoSelect", true).getBoolean();
        file.save();
    }

    public boolean isAutoSelect() { return autoSelect; }

    public void toggleAutoSelect() {
        autoSelect = !autoSelect;
        file.get("general", "autoSelect", true).set(autoSelect);
        file.save();
    }
}
