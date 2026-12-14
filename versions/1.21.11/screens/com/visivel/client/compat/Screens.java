package com.visivel.client.compat;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

public final class Screens {
    public static boolean isOpen(Minecraft client) {
        return client.screen != null;
    }

    public static void show(Minecraft client, Screen screen) {
        client.setScreen(screen);
    }
}
