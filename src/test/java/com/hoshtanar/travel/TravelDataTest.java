package com.hoshtanar.travel;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TravelDataTest {

    @TempDir
    Path dir;

    private void file(String name, String... lines) throws IOException {
        Files.write(dir.resolve(name), List.of(lines), StandardCharsets.UTF_8);
    }

    @Test
    @DisplayName("Good lines are loaded, bad lines are reported with file name and line number")
    void goodAndBadLines() throws IOException {
        file("offers.txt",
                "pl\tJaponia\t2015-09-01\t2015-10-01\tjezioro\t10000,20\tPLN",
                "pl\tJaponia\t2015-09-01\t2015-10-01\tplaża\t100\tPLN",
                "",
                "en_GB\tItaly\t2015-07-10\t2015-07-30\tsea\t1,200.50\tEUR");

        TravelData data = new TravelData(dir);

        assertEquals(2, data.getOffers().size());
        assertEquals(1, data.getErrors().size());
        assertTrue(data.getErrors().get(0).startsWith("offers.txt, line 2:"));
    }

    @Test
    @DisplayName("Before the fix, one bad line threw away the whole file")
    void oneBadLineDoesNotStopTheFile() throws IOException {
        file("offers.txt",
                "pl\tJaponia\tnot-a-date\t2015-10-01\tjezioro\t100\tPLN",
                "pl\tJaponia\t2015-09-01\t2015-10-01\tjezioro\t100\tPLN");

        TravelData data = new TravelData(dir);

        assertEquals(1, data.getOffers().size());
    }

    @Test
    @DisplayName("All files in the folder are read, in name order")
    void severalFiles() throws IOException {
        file("b.txt", "en_GB\tItaly\t2015-07-10\t2015-07-30\tsea\t200\tEUR");
        file("a.txt", "pl\tJaponia\t2015-09-01\t2015-10-01\tjezioro\t100\tPLN");

        TravelData data = new TravelData(dir);

        assertEquals(List.of("JP", "IT"),
                data.getOffers().stream().map(Offer::countryCode).toList());
    }

    @Test
    @DisplayName("A missing folder gives an error instead of an empty list without a word")
    void missingFolder() {
        TravelData data = new TravelData(dir.resolve("does-not-exist"));

        assertTrue(data.getOffers().isEmpty());
        assertEquals(1, data.getErrors().size());
    }
}
