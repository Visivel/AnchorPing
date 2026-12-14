package com.visivel.client.integration;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import com.visivel.client.AnchorPingClient;
import com.visivel.client.view.ConfigScreen;

public final class ModMenu implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return parent -> new ConfigScreen(parent, AnchorPingClient.editConfig());
    }
}
