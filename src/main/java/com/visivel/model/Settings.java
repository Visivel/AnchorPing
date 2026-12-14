package com.visivel.model;

import com.visivel.registry.LanguageRegistry;

import java.util.Map;

public record Settings(boolean enabled, String language) {
    public static final Settings DEFAULT = new Settings(true, LanguageRegistry.AUTO);

    public Settings {
        language = LanguageRegistry.resolve(language);
    }

    public static Settings from(Map<?, ?> data) {
        return new Settings(data.get("enabled") instanceof Boolean enabled ? enabled : DEFAULT.enabled,
                String.valueOf(data.get("language")));
    }

    public String yaml() {
        return "enabled: " + enabled + "\nlanguage: " + language + "\n";
    }
}
