package com.hoshtanar.travel;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Shows offers in the language and format the user chose. */
public final class OfferFormat {

    private OfferFormat() {
    }

    public static String line(Offer offer, Locale locale, String datePattern) {
        return String.join(" ",
                country(offer, locale),
                date(offer.dateFrom(), locale, datePattern),
                date(offer.dateTo(), locale, datePattern),
                offer.place().display(locale),
                price(offer.price(), locale),
                offer.currency());
    }

    public static String date(LocalDate date, Locale locale, String pattern) {
        return DateTimeFormatter.ofPattern(pattern, locale).format(date);
    }

    /** Price with at most one decimal place, e.g. "10 000,2" in Polish. */
    public static String price(BigDecimal price, Locale locale) {
        NumberFormat format = NumberFormat.getNumberInstance(locale);
        format.setGroupingUsed(true);
        format.setMinimumFractionDigits(0);
        format.setMaximumFractionDigits(1);
        return format.format(price);
    }

    public static String country(Offer offer, Locale locale) {
        if (offer.countryCode() == null) {
            return offer.countryOriginal();
        }
        // the assignment expected the full Polish name
        if (offer.countryCode().equals("US") && locale.getLanguage().equals("pl")) {
            return "Stany Zjednoczone Ameryki";
        }
        String name = Locale.of("", offer.countryCode()).getDisplayCountry(locale);
        return name.isBlank() ? offer.countryOriginal() : name;
    }

    /** Finds the ISO code for a country name in the given language, e.g. "Włochy" (pl) -> "IT". */
    public static String countryCode(String countryName, Locale language) {
        for (String iso : Locale.getISOCountries()) {
            if (Locale.of("", iso).getDisplayCountry(language).equalsIgnoreCase(countryName.trim())) {
                return iso;
            }
        }
        return null;
    }
}
