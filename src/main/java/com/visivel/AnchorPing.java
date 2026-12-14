package com.visivel;

import com.visivel.config.ConfigStore;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Path;

public final class AnchorPing implements ModInitializer {
    public static final String MOD_ID = "anchorping";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    private static ConfigStore config;

    @Override
    public void onInitialize() {
        config = new ConfigStore(getConfigDir());
    }

    public static Path getConfigDir() {
        return FabricLoader.getInstance().getConfigDir().resolve(MOD_ID);
    }

    public static ConfigStore getConfig() {
        return config;
    }

    public static boolean isEnabled() {
        return config != null && config.getSettings().enabled();
    }
}
