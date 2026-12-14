package com.visivel.config;

import com.visivel.model.Settings;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class ConfigStoreTest {
    @TempDir Path directory;

    @Test
    void savesInOrder() throws IOException {
        var store = new ConfigStore(directory);
        assertEquals(Settings.DEFAULT, store.getSettings());
        assertFalse(Files.exists(directory.resolve("language.yml")));
        store.save(new Settings(true, "en_us"));
        var settings = new Settings(false, "pt_br");
        store.save(settings).join();
        assertEquals("enabled: false\nlanguage: pt_br\n", Files.readString(directory.resolve("config.yml")));
        assertEquals(settings, new ConfigStore(directory).getSettings());
    }

    @Test
    void keepsInvalidSettings() throws IOException {
        var file = directory.resolve("config.yml");
        Files.writeString(file, "enabled: nope\nlanguage: xy\n");
        assertEquals(Settings.DEFAULT, new ConfigStore(directory).getSettings());
        assertEquals("enabled: nope\nlanguage: xy\n", Files.readString(file));
    }
}
