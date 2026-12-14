package com.visivel.client.controller;

import com.visivel.client.lang.Translations;
import com.visivel.config.ConfigStore;
import com.visivel.model.Settings;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class ConfigControllerTest {
    @TempDir Path directory;

    @Test
    void editsStayLocal() {
        var store = new ConfigStore(directory);
        var editor = new ConfigController(store, new Translations(directory), "en_us");
        editor.setEnabled(false);
        editor.setLanguage("pt_br");
        assertFalse(editor.isEnabled());
        assertEquals("Salvar", editor.text("save"));
        assertEquals(Settings.DEFAULT, store.getSettings());
        assertEquals(Settings.DEFAULT, new ConfigStore(directory).getSettings());
        editor.save().join();
        assertEquals(new Settings(false, "pt_br"), store.getSettings());
        assertEquals(store.getSettings(), new ConfigStore(directory).getSettings());
    }

    @Test
    void cyclesLanguages() {
        var editor = new ConfigController(new ConfigStore(directory), new Translations(directory), "pt_pt");
        assertEquals("Do jogo", editor.getLabel());
        editor.nextLanguage();
        assertEquals("pt_br", editor.getLanguage());
        assertEquals("Português (Brasil)", editor.getLabel());
        editor.nextLanguage();
        assertEquals("en_us", editor.getLanguage());
        assertEquals("English (US)", editor.getLabel());
        assertEquals("Save", editor.text("save"));
        editor.nextLanguage();
        assertEquals("auto", editor.getLanguage());
        assertEquals("Salvar", editor.text("save"));
    }

    @Test
    void fallsBackToAuto() {
        var editor = new ConfigController(new ConfigStore(directory), new Translations(directory), "de_de");
        editor.setLanguage("pt_br");
        editor.setLanguage("unknown");
        assertEquals("auto", editor.getLanguage());
        assertEquals("Game language", editor.getLabel());
        assertEquals("Save", editor.text("save"));
    }
}
