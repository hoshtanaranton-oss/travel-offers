package com.hoshtanar.travel;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** Saves offers to an Apache Derby database and reads them back. */
public class Database {

    private static final String TABLE_EXISTS = "X0Y32";

    private final String url;

    public Database(String url) {
        this.url = url;
    }

    /** Creates the table if needed and replaces its content with the given offers. */
    public void save(List<Offer> offers) {
        try (Connection conn = DriverManager.getConnection(url)) {
            createTable(conn);
            conn.setAutoCommit(false);

            try (Statement st = conn.createStatement()) {
                st.executeUpdate("DELETE FROM offers");
            }

            String sql = """
                    INSERT INTO offers (country_original, country_code, date_from, date_to, place, price, currency)
                    VALUES (?, ?, ?, ?, ?, ?, ?)
                    """;
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                for (Offer o : offers) {
                    ps.setString(1, o.countryOriginal());
                    ps.setString(2, o.countryCode());
                    ps.setDate(3, Date.valueOf(o.dateFrom()));
                    ps.setDate(4, Date.valueOf(o.dateTo()));
                    ps.setString(5, o.place().name());
                    ps.setBigDecimal(6, o.price());
                    ps.setString(7, o.currency());
                    ps.addBatch();
                }
                ps.executeBatch();
            }
            conn.commit();
        } catch (SQLException e) {
            throw new RuntimeException("Database error: " + e.getMessage(), e);
        }
    }

    public List<Offer> loadAll() {
        List<Offer> result = new ArrayList<>();
        String sql = """
                SELECT country_original, country_code, date_from, date_to, place, price, currency
                FROM offers ORDER BY id
                """;
        try (Connection conn = DriverManager.getConnection(url);
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                result.add(new Offer(
                        rs.getString("country_original"),
                        rs.getString("country_code"),
                        rs.getDate("date_from").toLocalDate(),
                        rs.getDate("date_to").toLocalDate(),
                        Place.valueOf(rs.getString("place")),
                        rs.getBigDecimal("price"),
                        rs.getString("currency")));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Cannot read offers from the database: " + e.getMessage(), e);
        }
        return result;
    }

    private void createTable(Connection conn) throws SQLException {
        // Derby has no "CREATE TABLE IF NOT EXISTS", so we ignore the "table exists" error
        try (Statement st = conn.createStatement()) {
            st.executeUpdate("""
                    CREATE TABLE offers (
                      id               INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                      country_original VARCHAR(128) NOT NULL,
                      country_code     CHAR(2),
                      date_from        DATE NOT NULL,
                      date_to          DATE NOT NULL,
                      place            VARCHAR(16) NOT NULL,
                      price            DECIMAL(12, 2) NOT NULL,
                      currency         CHAR(3) NOT NULL
                    )
                    """);
        } catch (SQLException e) {
            if (!TABLE_EXISTS.equals(e.getSQLState())) {
                throw e;
            }
        }
    }
}
