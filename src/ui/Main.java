
package ui;

import database.DatabaseConnection;
import service.StockService;

import java.sql.Connection;

public class Main {

    public static void main(String[] args) {

        System.out.println("==================================");
        System.out.println("       Welcome to MedSync");
        System.out.println("==================================");

        // Verify database connection
        try (Connection con = DatabaseConnection.getConnection()) {

            if (con == null) {
                System.out.println("Database unavailable. Exiting.");
                return;
            }

            System.out.println("MySQL database ready!");

        } catch (Exception e) {
            System.out.println("Database error: " + e.getMessage());
            return;
        }

        // Do not load SampleData.
        // Medicines and batches now come from MySQL.
        StockService stock = new StockService();

        MenuHandler menu = new MenuHandler(stock);
        menu.start();
    }
}
