package com.hoshtanar.travel;

import javax.swing.*;
import javax.swing.table.AbstractTableModel;
import java.awt.*;
import java.util.List;
import java.util.Locale;

/** A window with a table of offers. The language and date format can be changed. */
public class OffersWindow {

    private static final String[] LOCALES = {"pl_PL", "en_GB", "de_DE"};
    private static final String[] DATE_PATTERNS = {"yyyy-MM-dd", "dd.MM.yyyy", "dd/MM/yyyy", "d MMMM yyyy"};

    public static void show(List<Offer> offers) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Travel Offers");
            frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
            frame.setLayout(new BorderLayout());

            JComboBox<String> localeBox = new JComboBox<>(LOCALES);
            JComboBox<String> dateBox = new JComboBox<>(DATE_PATTERNS);

            JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
            top.add(new JLabel("Language:"));
            top.add(localeBox);
            top.add(Box.createHorizontalStrut(12));
            top.add(new JLabel("Date format:"));
            top.add(dateBox);

            OffersTableModel model = new OffersTableModel(offers, LOCALES[0], DATE_PATTERNS[0]);
            JTable table = new JTable(model);
            table.setFillsViewportHeight(true);

            Runnable update = () -> model.setFormat(
                    (String) localeBox.getSelectedItem(),
                    (String) dateBox.getSelectedItem());
            localeBox.addActionListener(e -> update.run());
            dateBox.addActionListener(e -> update.run());

            frame.add(top, BorderLayout.NORTH);
            frame.add(new JScrollPane(table), BorderLayout.CENTER);
            frame.setSize(900, 420);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }

    static class OffersTableModel extends AbstractTableModel {

        private static final String[] COLUMNS = {"Country", "Departure", "Return", "Place", "Price", "Currency"};

        private final List<Offer> offers;
        private Locale locale;
        private String datePattern;

        OffersTableModel(List<Offer> offers, String localeTag, String datePattern) {
            this.offers = offers;
            setFormat(localeTag, datePattern);
        }

        void setFormat(String localeTag, String datePattern) {
            this.locale = OfferParser.parseLocale(localeTag);
            this.datePattern = datePattern;
            fireTableDataChanged();
        }

        @Override
        public int getRowCount() {
            return offers.size();
        }

        @Override
        public int getColumnCount() {
            return COLUMNS.length;
        }

        @Override
        public String getColumnName(int column) {
            return COLUMNS[column];
        }

        @Override
        public Object getValueAt(int row, int column) {
            Offer o = offers.get(row);
            return switch (column) {
                case 0 -> OfferFormat.country(o, locale);
                case 1 -> OfferFormat.date(o.dateFrom(), locale, datePattern);
                case 2 -> OfferFormat.date(o.dateTo(), locale, datePattern);
                case 3 -> o.place().display(locale);
                case 4 -> OfferFormat.price(o.price(), locale);
                case 5 -> o.currency();
                default -> "";
            };
        }
    }
}
