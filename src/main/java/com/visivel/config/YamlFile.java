package com.visivel.config;

import com.visivel.AnchorPing;
import org.snakeyaml.engine.v2.api.Load;
import org.snakeyaml.engine.v2.api.LoadSettings;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Map;

public final class YamlFile {
    private static final LoadSettings YAML = LoadSettings.builder().setCodePointLimit(65536)
            .setMaxAliasesForCollections(0).setAllowDuplicateKeys(false).build();

    private YamlFile() {}

    public static Map<?, ?> load(Path file, byte[] defaults) {
        try {
            if (Files.notExists(file)) {
                Files.createDirectories(file.getParent());
                Files.write(file, defaults, StandardOpenOption.CREATE_NEW);
            }
            try (var input = Files.newInputStream(file)) {
                return read(input);
            }
        } catch (IOException | RuntimeException e) {
            AnchorPing.LOGGER.warn("Cannot read {}; using defaults", file, e);
            return Map.of();
        }
    }

    public static Map<?, ?> read(InputStream input) {
        return new Load(YAML).loadFromInputStream(input) instanceof Map<?, ?> values ? values : Map.of();
    }
}
