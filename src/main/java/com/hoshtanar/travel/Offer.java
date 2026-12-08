package com.hoshtanar.travel;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * One travel offer.
 *
 * @param countryOriginal country name as the supplier wrote it
 * @param countryCode     ISO code like "IT", or null if the name was not recognised
 */
public record Offer(String countryOriginal,
                    String countryCode,
                    LocalDate dateFrom,
                    LocalDate dateTo,
                    Place place,
                    BigDecimal price,
                    String currency) {
}
