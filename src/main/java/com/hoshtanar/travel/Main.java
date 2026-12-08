package com.hoshtanar.travel;

import java.nio.file.Path;
import java.util.List;

public class Main {

    public static void main(String[] args) {
        // keep Derby's log file inside target/ instead of the project folder
        System.setProperty("derby.stream.error.file", "target/derby.log");

        Path dataDir = Path.of(args.length > 0 ? args[0] : "data");
        TravelData travelData = new TravelData(dataDir);

        for (String locale : List.of("pl_PL", "en_GB")) {
            System.out.println("--- " + locale + " ---");
            travelData.getOffersDescriptionsList(locale, "yyyy-MM-dd").forEach(System.out::println);
        }

        if (!travelData.getErrors().isEmpty()) {
            System.out.println();
            System.out.println("Skipped lines:");
            travelData.getErrors().forEach(error -> System.out.println("  " + error));
        }

        Database db = new Database("jdbc:derby:target/travelDB;create=true");
        db.save(travelData.getOffers());
        OffersWindow.show(db.loadAll());
    }
}
