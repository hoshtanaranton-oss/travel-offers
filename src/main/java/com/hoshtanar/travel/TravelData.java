package com.hoshtanar.travel;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;

/**
 * Reads all supplier files from a folder.
 * Bad lines are skipped, but every one of them is reported in {@link #getErrors()}.
 */
public class TravelData {

    private final List<Offer> offers = new ArrayList<>();
    private final List<String> errors = new ArrayList<>();

    public TravelData(Path dataDir) {
        if (!Files.isDirectory(dataDir)) {
            errors.add("Folder not found: " + dataDir.toAbsolutePath());
            return;
        }
        try (Stream<Path> files = Files.list(dataDir)) {
            files.filter(Files::isRegularFile)
                    .sorted()
                    .forEach(this::readFile);
        } catch (IOException e) {
            errors.add("Cannot read folder " + dataDir + ": " + e.getMessage());
        }
    }

    private void readFile(Path file) {
        List<String> lines;
        try {
            lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        } catch (IOException e) {
            errors.add(file.getFileName() + ": cannot read the file (" + e.getMessage() + ")");
            return;
        }

        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            if (line.isBlank()) {
                continue;
            }
            try {
                offers.add(OfferParser.parseLine(line));
            } catch (OfferParseException e) {
                errors.add(file.getFileName() + ", line " + (i + 1) + ": " + e.getMessage());
            }
        }
    }

    public List<Offer> getOffers() {
        return Collections.unmodifiableList(offers);
    }

    public List<String> getErrors() {
        return Collections.unmodifiableList(errors);
    }

    /** All offers as text lines, e.g. for locale "pl_PL" and pattern "yyyy-MM-dd". */
    public List<String> getOffersDescriptionsList(String localeTag, String datePattern) {
        Locale locale = OfferParser.parseLocale(localeTag);
        return offers.stream()
                .map(offer -> OfferFormat.line(offer, locale, datePattern))
                .toList();
    }
}
