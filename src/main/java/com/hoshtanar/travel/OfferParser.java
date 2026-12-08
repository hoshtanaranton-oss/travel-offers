package com.hoshtanar.travel;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.NumberFormat;
import java.text.ParsePosition;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Currency;
import java.util.Locale;

/**
 * Reads one line of a supplier file:
 * locale, country, date from, date to, place, price, currency (separated by tabs).
 */
public final class OfferParser {

    private OfferParser() {
    }

    public static Offer parseLine(String line) {
        String[] parts = line.trim().split("\t");
        if (parts.length != 7) {
            throw new OfferParseException("expected 7 columns separated by tabs, found " + parts.length);
        }

        Locale supplierLocale = parseLocale(parts[0]);
        String country = parts[1].trim();
        LocalDate from = parseDate(parts[2]);
        LocalDate to = parseDate(parts[3]);
        if (to.isBefore(from)) {
            throw new OfferParseException("return date " + to + " is before departure " + from);
        }

        Place place = Place.parse(parts[4])
                .orElseThrow(() -> new OfferParseException("unknown place '" + parts[4].trim() + "'"));
        BigDecimal price = parsePrice(parts[5], supplierLocale);
        String currency = parseCurrency(parts[6]);
        String countryCode = OfferFormat.countryCode(country, supplierLocale);

        return new Offer(country, countryCode, from, to, place, price, currency);
    }

    static Locale parseLocale(String tag) {
        String t = tag.trim();
        if (t.isEmpty()) {
            throw new OfferParseException("locale is empty");
        }
        return Locale.forLanguageTag(t.replace('_', '-'));
    }

    private static LocalDate parseDate(String text) {
        try {
            return LocalDate.parse(text.trim());
        } catch (DateTimeParseException e) {
            throw new OfferParseException("wrong date '" + text.trim() + "', expected yyyy-MM-dd");
        }
    }

    /**
     * Parses the price in the supplier's format, e.g. "10000,20" (pl) or "5,400.20" (en).
     * The whole text must be a number: "10 000,20" used to be read as 10.
     */
    static BigDecimal parsePrice(String text, Locale locale) {
        DecimalFormat format = (DecimalFormat) NumberFormat.getNumberInstance(locale);
        format.setParseBigDecimal(true);

        // Polish uses a non-breaking space between thousands; accept a normal space too
        char grouping = DecimalFormatSymbols.getInstance(locale).getGroupingSeparator();
        String s = text.trim();
        if (Character.isSpaceChar(grouping)) {
            s = s.replace(' ', grouping);
        }

        ParsePosition position = new ParsePosition(0);
        BigDecimal value = (BigDecimal) format.parse(s, position);
        if (value == null || position.getIndex() != s.length()) {
            throw new OfferParseException("wrong price '" + text.trim() + "' for locale " + locale.toLanguageTag());
        }
        if (value.signum() < 0) {
            throw new OfferParseException("price cannot be negative: " + text.trim());
        }
        return value;
    }

    private static String parseCurrency(String text) {
        String code = text.trim().toUpperCase(Locale.ROOT);
        try {
            return Currency.getInstance(code).getCurrencyCode();
        } catch (IllegalArgumentException e) {
            throw new OfferParseException("unknown currency '" + text.trim() + "'");
        }
    }
}
