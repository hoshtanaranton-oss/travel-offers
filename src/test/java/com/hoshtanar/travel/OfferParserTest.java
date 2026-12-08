package com.hoshtanar.travel;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.*;

class OfferParserTest {

    private static final Locale PL = Locale.forLanguageTag("pl-PL");
    private static final Locale EN = Locale.forLanguageTag("en-GB");

    @Test
    @DisplayName("A correct Polish line is read fully")
    void readsPolishLine() {
        Offer offer = OfferParser.parseLine("pl_PL\tWłochy\t2015-07-10\t2015-07-30\tmorze\t4000,10\tPLN");

        assertEquals("Włochy", offer.countryOriginal());
        assertEquals("IT", offer.countryCode());
        assertEquals(LocalDate.of(2015, 7, 10), offer.dateFrom());
        assertEquals(LocalDate.of(2015, 7, 30), offer.dateTo());
        assertEquals(Place.SEA, offer.place());
        assertEquals(new BigDecimal("4000.10"), offer.price());
        assertEquals("PLN", offer.currency());
    }

    @Test
    @DisplayName("An English line with a comma between thousands")
    void readsEnglishLine() {
        Offer offer = OfferParser.parseLine("en_GB\tUnited States\t2015-07-10\t2015-08-30\tmountains\t5,400.20\tUSD");

        assertEquals("US", offer.countryCode());
        assertEquals(Place.MOUNTAINS, offer.place());
        assertEquals(new BigDecimal("5400.20"), offer.price());
    }

    @Test
    @DisplayName("Bug fix: '10 000,20' is 10000.20, not 10")
    void priceWithSpaceBetweenThousands() {
        assertEquals(new BigDecimal("10000.20"), OfferParser.parsePrice("10 000,20", PL));
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "4000,10  | pl-PL | 4000.10",
            "4000     | pl-PL | 4000",
            "5,400.20 | en-GB | 5400.20",
            "12.5     | en-GB | 12.5"
    })
    @DisplayName("Prices are read in the supplier's number format")
    void pricesInDifferentFormats(String text, String locale, String expected) {
        assertEquals(new BigDecimal(expected), OfferParser.parsePrice(text, Locale.forLanguageTag(locale)));
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "1x0      | pl-PL",
            "abc      | en-GB",
            "100 PLN  | pl-PL",
            "-50      | en-GB"
    })
    @DisplayName("Wrong or negative prices are rejected")
    void wrongPrices(String text, String locale) {
        assertThrows(OfferParseException.class,
                () -> OfferParser.parsePrice(text, Locale.forLanguageTag(locale)));
    }

    @Test
    @DisplayName("An unknown place is an error, not 'sea' by default")
    void unknownPlace() {
        OfferParseException e = assertThrows(OfferParseException.class,
                () -> OfferParser.parseLine("pl\tJaponia\t2015-09-01\t2015-10-01\tplaża\t100\tPLN"));
        assertTrue(e.getMessage().contains("plaża"));
    }

    @Test
    @DisplayName("The return date cannot be before the departure")
    void returnBeforeDeparture() {
        assertThrows(OfferParseException.class,
                () -> OfferParser.parseLine("pl\tJaponia\t2015-10-01\t2015-09-01\tjezioro\t100\tPLN"));
    }

    @Test
    @DisplayName("A wrong date is an error")
    void wrongDate() {
        assertThrows(OfferParseException.class,
                () -> OfferParser.parseLine("pl\tJaponia\t2015-13-01\t2015-10-01\tjezioro\t100\tPLN"));
    }

    @Test
    @DisplayName("An unknown currency is an error")
    void unknownCurrency() {
        assertThrows(OfferParseException.class,
                () -> OfferParser.parseLine("pl\tJaponia\t2015-09-01\t2015-10-01\tjezioro\t100\tXYZ"));
    }

    @Test
    @DisplayName("A line with missing columns is an error")
    void missingColumns() {
        assertThrows(OfferParseException.class, () -> OfferParser.parseLine("pl\tJaponia\t2015-09-01"));
    }

    @Test
    @DisplayName("An unknown country is kept as written, without an ISO code")
    void unknownCountry() {
        Offer offer = OfferParser.parseLine("pl\tAtlantyda\t2015-09-01\t2015-10-01\tmorze\t100\tPLN");
        assertEquals("Atlantyda", offer.countryOriginal());
        assertNull(offer.countryCode());
    }

    @Test
    @DisplayName("Place names work in Polish, English and German")
    void placeNames() {
        assertEquals(Place.MOUNTAINS, Place.parse("góry").orElseThrow());
        assertEquals(Place.LAKE, Place.parse("Lake").orElseThrow());
        assertEquals(Place.SEA, Place.parse("Meer").orElseThrow());
        assertTrue(Place.parse("beach").isEmpty());
    }

    @Test
    @DisplayName("Locale tags with '_' and '-' both work")
    void localeTags() {
        assertEquals(EN, OfferParser.parseLocale("en_GB"));
        assertEquals(EN, OfferParser.parseLocale("en-GB"));
    }
}
