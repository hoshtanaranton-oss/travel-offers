package com.hoshtanar.travel;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertEquals;

class OfferFormatTest {

    private static final Locale PL = Locale.forLanguageTag("pl-PL");
    private static final Locale EN = Locale.forLanguageTag("en-GB");
    private static final Locale DE = Locale.forLanguageTag("de-DE");

    private final Offer italy = new Offer("Włochy", "IT",
            LocalDate.of(2015, 7, 10), LocalDate.of(2015, 7, 30),
            Place.SEA, new BigDecimal("4000.10"), "PLN");

    /** Java puts a non-breaking space between thousands in Polish; we compare with a normal space. */
    private static String normalSpaces(String s) {
        return s.replace(' ', ' ').replace(' ', ' ');
    }

    @Test
    @DisplayName("Country name is translated")
    void countryName() {
        assertEquals("Włochy", OfferFormat.country(italy, PL));
        assertEquals("Italy", OfferFormat.country(italy, EN));
        assertEquals("Italien", OfferFormat.country(italy, DE));
    }

    @Test
    @DisplayName("USA in Polish gets the full name")
    void usaInPolish() {
        Offer usa = new Offer("United States", "US", italy.dateFrom(), italy.dateTo(),
                Place.MOUNTAINS, BigDecimal.TEN, "USD");
        assertEquals("Stany Zjednoczone Ameryki", OfferFormat.country(usa, PL));
    }

    @Test
    @DisplayName("Price has at most one decimal place and a thousands separator")
    void price() {
        assertEquals("4 000,1", normalSpaces(OfferFormat.price(new BigDecimal("4000.10"), PL)));
        assertEquals("4,000.1", OfferFormat.price(new BigDecimal("4000.10"), EN));
        assertEquals("250", OfferFormat.price(new BigDecimal("250.00"), EN));
    }

    @Test
    @DisplayName("Dates use the chosen pattern and language")
    void dates() {
        LocalDate date = LocalDate.of(2015, 7, 10);
        assertEquals("2015-07-10", OfferFormat.date(date, PL, "yyyy-MM-dd"));
        assertEquals("10.07.2015", OfferFormat.date(date, PL, "dd.MM.yyyy"));
        assertEquals("10 lipca 2015", OfferFormat.date(date, PL, "d MMMM yyyy"));
        assertEquals("10 July 2015", OfferFormat.date(date, EN, "d MMMM yyyy"));
    }

    @Test
    @DisplayName("Whole line in Polish and in English")
    void wholeLine() {
        assertEquals("Włochy 2015-07-10 2015-07-30 morze 4 000,1 PLN",
                normalSpaces(OfferFormat.line(italy, PL, "yyyy-MM-dd")));
        assertEquals("Italy 2015-07-10 2015-07-30 sea 4,000.1 PLN",
                OfferFormat.line(italy, EN, "yyyy-MM-dd"));
    }
}
