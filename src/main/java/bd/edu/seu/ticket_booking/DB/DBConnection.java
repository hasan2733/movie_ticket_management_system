
package bd.edu.seu.ticket_booking.DB;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Database connection settings.
 *
 * Configure these environment variables before running the app:
 *   DB_URL      (default: jdbc:mysql://localhost/movie_ticket_db)
 *   DB_USER     (default: root)
 *   DB_PASSWORD (default: empty)
 *
 * Never hard-code a real password in source code.
 */
public class DBConnection {
    private static final String DB_URL =
            envOrDefault("DB_URL", "jdbc:mysql://localhost/movie_ticket_db");
    private static final String DB_USER = envOrDefault("DB_USER", "root");
    private static final String DB_PASSWORD = envOrDefault("DB_PASSWORD", "");

    private static String envOrDefault(String name, String fallback) {
        String value = System.getenv(name);
        return (value == null || value.isBlank()) ? fallback : value;
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }
}
