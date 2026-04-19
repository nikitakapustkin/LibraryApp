package org.nikitakapustkin.library.service;

public enum SortKey {
    TITLE, AUTHOR, YEAR;

    public static SortKey parseOrNull(String raw) {
        if (raw == null) {
            return null;
        }
        String norm = raw.trim().toUpperCase();
        for (SortKey k : values()) {
            if (k.name().equals(norm)) {
                return k;
            }
        }
        return null;
    }
}
