package com.hoshtanar.travel;

import java.util.Locale;
import java.util.Optional;

public enum Place {
    SEA, LAKE, MOUNTAINS;

    /** Reads the place name in Polish, English or German. Empty if the word is unknown. */
    public static Optional<Place> parse(String text) {
        String s = text == null ? "" : text.trim().toLowerCase(Locale.ROOT);
        return switch (s) {
            case "morze", "sea", "meer" -> Optional.of(SEA);
            case "jezioro", "lake", "see" -> Optional.of(LAKE);
            case "góry", "gory", "mountains", "mountain", "berge", "gebirge" -> Optional.of(MOUNTAINS);
            default -> Optional.empty();
        };
    }

    public String display(Locale locale) {
        return switch (locale.getLanguage()) {
            case "pl" -> switch (this) {
                case SEA -> "morze";
                case LAKE -> "jezioro";
                case MOUNTAINS -> "góry";
            };
            case "de" -> switch (this) {
                case SEA -> "Meer";
                case LAKE -> "See";
                case MOUNTAINS -> "Berge";
            };
            default -> switch (this) {
                case SEA -> "sea";
                case LAKE -> "lake";
                case MOUNTAINS -> "mountains";
            };
        };
    }
}
