
package org.example;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class CountryReport {

    // US1: All countries worldwide
    public static void allCountries(Connection connection) throws Exception {
        String sql = """
                SELECT Code, Name, Continent, Region, Population, Capital
                FROM country
                ORDER BY Population DESC
                """;

        executeReport(connection, sql, null, null);
    }

    // US2: All countries in a selected continent
    public static void countriesByContinent(Connection connection,
                                            String continent) throws Exception {
        String sql = """
                SELECT Code, Name, Continent, Region, Population, Capital
                FROM country
                WHERE Continent = ?
                ORDER BY Population DESC
                """;

        executeReport(connection, sql, continent, null);
    }

    // US3: All countries in a selected region
    public static void countriesByRegion(Connection connection,
                                         String region) throws Exception {
        String sql = """
                SELECT Code, Name, Continent, Region, Population, Capital
                FROM country
                WHERE Region = ?
                ORDER BY Population DESC
                """;

        executeReport(connection, sql, region, null);
    }

    // US4: Top N countries worldwide
    public static void topCountries(Connection connection,
                                    int limit) throws Exception {
        String sql = """
                SELECT Code, Name, Continent, Region, Population, Capital
                FROM country
                ORDER BY Population DESC
                LIMIT ?
                """;

        executeReport(connection, sql, null, limit);
    }

    // US5: Top N countries in a selected continent
    public static void topCountriesByContinent(Connection connection,
                                               String continent,
                                               int limit) throws Exception {
        String sql = """
                SELECT Code, Name, Continent, Region, Population, Capital
                FROM country
                WHERE Continent = ?
                ORDER BY Population DESC
                LIMIT ?
                """;

        executeReport(connection, sql, continent, limit);
    }

    // US6: Top N countries in a selected region
    public static void topCountriesByRegion(Connection connection,
                                            String region,
                                            int limit) throws Exception {
        String sql = """
                SELECT Code, Name, Continent, Region, Population, Capital
                FROM country
                WHERE Region = ?
                ORDER BY Population DESC
                LIMIT ?
                """;

        executeReport(connection, sql, region, limit);
    }

    // Shared method for executing and displaying reports
    private static void executeReport(Connection connection,
                                      String sql,
                                      String filter,
                                      Integer limit) throws Exception {

        if (limit != null && limit <= 0) {
            throw new IllegalArgumentException("Limit must be greater than zero.");
        }

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            int parameter = 1;

            if (filter != null) {
                statement.setString(parameter++, filter);
            }

            if (limit != null) {
                statement.setInt(parameter, limit);
            }

            try (ResultSet results = statement.executeQuery()) {

                System.out.printf("%-6s %-30s %-20s %-25s %15s %-25s%n",
                        "Code", "Name", "Continent", "Region",
                        "Population", "Capital");

                System.out.println("---------------------------------------------------------------------------------------------------------------");

                int count = 0;

                while (results.next()) {
                    System.out.printf("%-6s %-30s %-20s %-25s %,15d %-25s%n",
                            results.getString("Code"),
                            results.getString("Name"),
                            results.getString("Continent"),
                            results.getString("Region"),
                            results.getLong("Population"),
                            results.getString("Capital") == null
                                    ? "Unknown"
                                    : results.getString("Capital"));

                    count++;
                }

                System.out.println("\nTotal countries displayed: " + count);
            }
        }
    }
}
