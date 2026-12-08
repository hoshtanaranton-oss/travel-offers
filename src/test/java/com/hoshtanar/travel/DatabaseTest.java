package com.hoshtanar.travel;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Uses an in-memory Derby database, so nothing is written to disk. */
class DatabaseTest {

    private final Offer japan = new Offer("Japonia", "JP",
            LocalDate.of(2015, 9, 1), LocalDate.of(2015, 10, 1),
            Place.LAKE, new BigDecimal("10000.20"), "PLN");

    private final Offer atlantis = new Offer("Atlantyda", null,
            LocalDate.of(2016, 1, 1), LocalDate.of(2016, 1, 8),
            Place.SEA, new BigDecimal("99.99"), "EUR");

    @Test
    @DisplayName("Offers come back from the database exactly as they were saved")
    void saveAndLoad() {
        Database db = new Database("jdbc:derby:memory:saveAndLoad;create=true");

        db.save(List.of(japan, atlantis));

        assertEquals(List.of(japan, atlantis), db.loadAll());
    }

    @Test
    @DisplayName("Saving again replaces the old offers instead of adding duplicates")
    void saveTwice() {
        Database db = new Database("jdbc:derby:memory:saveTwice;create=true");

        db.save(List.of(japan, atlantis));
        db.save(List.of(japan));

        assertEquals(List.of(japan), db.loadAll());
    }
}
