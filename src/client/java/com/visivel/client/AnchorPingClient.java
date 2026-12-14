package com.visivel.client;

import com.visivel.AnchorPing;
import com.visivel.client.controller.ConfigController;
import com.visivel.client.lang.Translations;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.Minecraft;

public final class AnchorPingClient implements ClientModInitializer {
    private static Translations translations;

    @Override
    public void onInitializeClient() {
        translations = new Translations(AnchorPing.getConfigDir());
    }

    public static ConfigController editConfig() {
        return new ConfigController(AnchorPing.getConfig(), translations,
                Minecraft.getInstance().getLanguageManager().getSelected());
    }
}
