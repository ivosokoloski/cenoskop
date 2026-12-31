package com.cenoskop.shared;

import java.util.Locale;

/** Makes product names comparable (ADR-0017). */
public final class ProductNames {

    private ProductNames() {}

    public static String normalize(String name) {
        name = name.strip();
        name = name.replaceAll("\\s+", " ");
        name = name.toUpperCase(Locale.ROOT);
        return name;
    }
}
