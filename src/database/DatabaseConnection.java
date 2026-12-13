package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    private static final String URL =
            System.getenv("MEDSYNC_DB_URL");

    private static final String USER =
            System.getenv("MEDSYNC_DB_USER");

    private static final String PASSWORD =
            System.getenv("MEDSYNC_DB_PASSWORD");

    public static Connection getConnection() {

        try {
            if (URL == null || USER == null
                    || PASSWORD == null || PASSWORD.isBlank()) {
                System.out.println("Database credentials not configured!");
                return null;
            }

            return DriverManager.getConnection(URL, USER, PASSWORD);

        } catch (SQLException e) {
            System.out.println("Database Connection Failed!");
            e.printStackTrace();
            return null;
        }
    }
}