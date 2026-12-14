package com.visivel.client.lang;

import com.visivel.config.YamlFile;
import com.visivel.registry.LanguageRegistry;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Map;

public final class Translations {
    private final Map<?, ?> defaults;
    private final Map<?, ?> custom;

    public Translations(Path directory) {
        try (var input = Translations.class.getResourceAsStream("/assets/anchorping/language.yml")) {
            if (input == null) throw new IllegalStateException("Missing bundled language.yml");
            byte[] bundled = input.readAllBytes();
            defaults = YamlFile.read(new ByteArrayInputStream(bundled));
            custom = YamlFile.load(directory.resolve("language.yml"), bundled);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read bundled language.yml", e);
        }
    }

    public String text(String locale, String key) {
        String code = LanguageRegistry.locale(locale);
        if (custom.get(code) instanceof Map<?, ?> labels && labels.get(key) instanceof String text) return text;
        if (defaults.get(code) instanceof Map<?, ?> labels && labels.get(key) instanceof String text) return text;
        return key;
    }
}
