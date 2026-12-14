package com.visivel.client.view;

import com.visivel.client.compat.Screens;
import com.visivel.client.controller.ConfigController;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class ConfigScreen extends Screen {
    private final Screen parent;
    private final ConfigController config;

    public ConfigScreen(Screen parent, ConfigController config) {
        super(Component.literal("AnchorPing"));
        this.parent = parent;
        this.config = config;
    }

    @Override
    protected void init() {
        int w = Math.min(260, width - 20);
        int x = (width - w) / 2;
        int y = height / 2 - 32;
        int titleWidth = font.width(title);
        addRenderableWidget(new StringWidget((width - titleWidth) / 2, y - 25, titleWidth, font.lineHeight, title, font));
        button(x, y, w, config.text("enabled") + ": " + config.text(config.isEnabled() ? "yes" : "no"), b -> {
            config.setEnabled(!config.isEnabled());
            rebuildWidgets();
        });
        button(x, y + 24, w, config.text("language") + ": " + config.getLabel(), b -> {
            config.nextLanguage();
            rebuildWidgets();
        });
        button(x, y + 60, w / 2 - 2, config.text("cancel"), b -> onClose());
        button(x + w / 2 + 2, y + 60, w / 2 - 2, config.text("save"), b -> {
            config.save();
            onClose();
        });
    }

    private void button(int x, int y, int width, String text, Button.OnPress action) {
        addRenderableWidget(Button.builder(Component.literal(text), action).bounds(x, y, width, 20).build());
    }

    @Override
    public void onClose() {
        Screens.show(minecraft, parent);
    }
}
