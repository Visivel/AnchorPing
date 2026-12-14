package com.visivel;

import com.visivel.client.AnchorPingClient;
import com.visivel.client.bridge.AnchorLevel;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

class FabricIntegrationTest {
    @Test
    void loadsMixins() {
        assertTrue(AnchorLevel.class.isAssignableFrom(ClientLevel.class));
        checkHooks(ClientLevel.class, "update", "ack", "tick");
        checkHooks(MultiPlayerGameMode.class, "place", "charge");
    }

    private void checkHooks(Class<?> target, String... hooks) {
        var methods = Arrays.stream(target.getDeclaredMethods()).map(m -> m.getName()).toList();
        for (String hook : hooks) {
            assertTrue(methods.stream().anyMatch(name -> name.contains("anchorping$" + hook)), hook);
        }
    }

    @Test
    void loadsWithoutModMenu() {
        var main = entry("main", ModInitializer.class);
        var client = entry("client", ClientModInitializer.class);
        assertInstanceOf(AnchorPing.class, main);
        assertInstanceOf(AnchorPingClient.class, client);
        main.onInitialize();
        assertTrue(AnchorPing.isEnabled());
        client.onInitializeClient();
        assertTrue(Files.isRegularFile(AnchorPing.getConfigDir().resolve("language.yml")));
    }

    private <T> T entry(String name, Class<T> type) {
        return FabricLoader.getInstance().getEntrypointContainers(name, type).stream()
                .filter(mod -> mod.getProvider().getMetadata().getId().equals(AnchorPing.MOD_ID))
                .findFirst().orElseThrow().getEntrypoint();
    }
}
