package com.visivel.client.lang;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TranslationsTest {
    @TempDir Path directory;

    @Test
    void loadsOverrides() throws IOException {
        var defaults = new Translations(directory);
        assertEquals("Salvar", defaults.text("pt_br", "save"));
        assertEquals("Save", defaults.text("en_us", "save"));
        Files.writeString(directory.resolve("language.yml"), "pt_br:\n  save: Gravar\n");
        var custom = new Translations(directory);
        assertEquals("Gravar", custom.text("pt_br", "save"));
        assertEquals("Cancelar", custom.text("pt_br", "cancel"));
        assertEquals("Save", custom.text("fr_fr", "save"));
    }

    @Test
    void keepsInvalidYaml() throws IOException {
        var file = directory.resolve("language.yml");
        Files.writeString(file, "[broken");
        assertEquals("Save", new Translations(directory).text("en_us", "save"));
        assertEquals("[broken", Files.readString(file));
    }
}
