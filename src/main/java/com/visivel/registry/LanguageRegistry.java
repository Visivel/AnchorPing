package com.visivel.registry;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class LanguageRegistry {
    public static final String AUTO = "auto";
    private static final Map<String, String> LABELS = new LinkedHashMap<>();
    private static final List<String> ORDER;

    static {
        LABELS.put(AUTO, "");
        LABELS.put("pt_br", "Português (Brasil)");
        LABELS.put("en_us", "English (US)");
        ORDER = List.copyOf(LABELS.keySet());
    }

    private LanguageRegistry() {}

    public static String resolve(String code) {
        return LABELS.containsKey(code) ? code : AUTO;
    }

    public static String next(String code) {
        return ORDER.get((ORDER.indexOf(code) + 1) % ORDER.size());
    }

    public static String label(String code, String auto) {
        return AUTO.equals(code) ? auto : LABELS.getOrDefault(code, auto);
    }

    public static String locale(String code) {
        if (LABELS.containsKey(code) && !AUTO.equals(code)) return code;
        return code.startsWith("pt_") ? "pt_br" : "en_us";
    }
}
