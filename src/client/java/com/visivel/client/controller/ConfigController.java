package com.visivel.client.controller;

import com.visivel.client.lang.Translations;
import com.visivel.config.ConfigStore;
import com.visivel.model.Settings;
import com.visivel.registry.LanguageRegistry;

import java.util.concurrent.CompletableFuture;

public final class ConfigController {
    private final ConfigStore store;
    private final Translations translations;
    private final String gameLanguage;
    private Settings draft;

    public ConfigController(ConfigStore store, Translations translations, String gameLanguage) {
        this.store = store;
        this.translations = translations;
        this.gameLanguage = gameLanguage;
        draft = store.getSettings();
    }

    public boolean isEnabled() {
        return draft.enabled();
    }

    public void setEnabled(boolean enabled) {
        draft = new Settings(enabled, draft.language());
    }

    public String getLanguage() {
        return draft.language();
    }

    public void setLanguage(String code) {
        draft = new Settings(draft.enabled(), code);
    }

    public void nextLanguage() {
        setLanguage(LanguageRegistry.next(getLanguage()));
    }

    public String getLabel() {
        return LanguageRegistry.label(getLanguage(), text("auto"));
    }

    public String text(String key) {
        String code = LanguageRegistry.AUTO.equals(getLanguage()) ? gameLanguage : getLanguage();
        return translations.text(code, key);
    }

    public CompletableFuture<Void> save() {
        return store.save(draft);
    }
}
