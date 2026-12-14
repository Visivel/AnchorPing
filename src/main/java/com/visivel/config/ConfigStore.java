package com.visivel.config;

import com.visivel.AnchorPing;
import com.visivel.model.Settings;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.concurrent.CompletableFuture;

public final class ConfigStore {
    private final Path file;
    private Settings settings;
    private CompletableFuture<Void> writes = CompletableFuture.completedFuture(null);

    public ConfigStore(Path directory) {
        file = directory.resolve("config.yml");
        settings = Settings.from(YamlFile.load(file, Settings.DEFAULT.yaml().getBytes(StandardCharsets.UTF_8)));
    }

    public Settings getSettings() {
        return settings;
    }

    public CompletableFuture<Void> save(Settings next) {
        settings = next;
        writes = writes.thenRunAsync(() -> write(next));
        return writes;
    }

    private void write(Settings snapshot) {
        try {
            Path temp = file.resolveSibling("config.yml.tmp");
            Files.writeString(temp, snapshot.yaml());
            Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            AnchorPing.LOGGER.error("Cannot save {}", file, e);
        }
    }
}
