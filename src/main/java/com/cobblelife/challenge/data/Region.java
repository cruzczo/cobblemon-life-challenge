package com.cobblelife.challenge.data;

import java.util.Locale;
import java.util.Optional;

public enum Region {
    KANTO("Kanto"), JOHTO("Johto"), HOENN("Hoenn"), SINNOH("Sinnoh"), UNOVA("Unova"),
    KALOS("Kalos"), ALOLA("Alola"), GALAR("Galar"), PALDEA("Paldea");

    public final String display;
    Region(String display) { this.display = display; }

    public static Optional<Region> parse(String s) {
        if (s == null) return Optional.empty();
        String t = s.trim().toUpperCase(Locale.ROOT);
        for (Region r : values()) if (r.name().equals(t)) return Optional.of(r);
        return Optional.empty();
    }
}
