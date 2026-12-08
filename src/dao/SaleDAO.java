
package dao;

import database.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class SaleDAO {

    // Represents one medicine line in a sale
    public static class SaleLine {

        private int medicineId;
        private int quantity;
        private double unitPrice;

        public SaleLine(int medicineId, int quantity, double unitPrice) {
            this.medicineId = medicineId;
            this.quantity = quantity;
            this.unitPrice = unitPrice;
        }

        public int getMedicineId() {
            return medicineId;
        }

        public int getQuantity() {
            return quantity;
        }

        public double getUnitPrice() {
            return unitPrice;
        }

        public double getAmount() {
            return quantity * unitPrice;
        }
    }

    // CREATE: Save sale and its items together
    public int createSale(
            Integer patientId,
            double subtotal,
            double gst,
            double totalAmount,
            List<SaleLine> items) {

        if (items == null || items.isEmpty()
                || subtotal < 0 || gst < 0 || totalAmount < 0) {
            return -1;
        }

        String saleSQL =
                "INSERT INTO sales "
              + "(patient_id, subtotal, gst, total_amount) "
              + "VALUES (?, ?, ?, ?)";

        String itemSQL =
                "INSERT INTO sale_items "
              + "(sale_id, medicine_id, quantity, unit_price, amount) "
              + "VALUES (?, ?, ?, ?, ?)";

        Connection con = DatabaseConnection.getConnection();

        if (con == null) return -1;

        try (con) {

            con.setAutoCommit(false);

            try {
                int saleId;

                // Insert sale header
                try (PreparedStatement ps = con.prepareStatement(
                        saleSQL, Statement.RETURN_GENERATED_KEYS)) {

                    if (patientId == null) {
                        ps.setNull(1, java.sql.Types.INTEGER);
                    } else {
                        ps.setInt(1, patientId);
                    }

                    ps.setDouble(2, subtotal);
                    ps.setDouble(3, gst);
                    ps.setDouble(4, totalAmount);

                    ps.executeUpdate();

                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException("Sale ID was not generated.");
                        }

                        saleId = keys.getInt(1);
                    }
                }

                // Insert every sale item
                try (PreparedStatement ps = con.prepareStatement(itemSQL)) {

                    for (SaleLine item : items) {

                        if (item.getQuantity() <= 0
                                || item.getUnitPrice() < 0) {
                            throw new SQLException("Invalid sale item.");
                        }

                        ps.setInt(1, saleId);
                        ps.setInt(2, item.getMedicineId());
                        ps.setInt(3, item.getQuantity());
                        ps.setDouble(4, item.getUnitPrice());
                        ps.setDouble(5, item.getAmount());

                        ps.addBatch();
                    }

                    ps.executeBatch();
                }

                con.commit();
                return saleId;

            } catch (SQLException e) {
                con.rollback();
                throw e;
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return -1;
        }
    }

    // READ: Get all sales
    public void displayAllSales() {

        String sql = "SELECT * FROM sales ORDER BY sale_id DESC";

        Connection con = DatabaseConnection.getConnection();

        if (con == null) return;

        try (con;
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                System.out.println(
                        "Sale ID: " + rs.getInt("sale_id")
                        + " | Patient ID: " + rs.getObject("patient_id")
                        + " | Date: " + rs.getTimestamp("sale_date")
                        + " | Total: Rs. " + rs.getDouble("total_amount")
                );
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // READ: Get items belonging to a sale
    public void displaySaleItems(int saleId) {

        String sql =
                "SELECT si.*, m.name "
              + "FROM sale_items si "
              + "JOIN medicines m ON si.medicine_id = m.medicine_id "
              + "WHERE si.sale_id = ?";

        Connection con = DatabaseConnection.getConnection();

        if (con == null) return;

        try (con;
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, saleId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    System.out.println(
                            "Medicine: " + rs.getString("name")
                            + " | Quantity: " + rs.getInt("quantity")
                            + " | Unit Price: Rs. " + rs.getDouble("unit_price")
                            + " | Amount: Rs. " + rs.getDouble("amount")
                    );
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // READ: Get total sales revenue
    public double getTotalRevenue() {

        String sql = "SELECT COALESCE(SUM(total_amount), 0) FROM sales";

        Connection con = DatabaseConnection.getConnection();

        if (con == null) return 0;

        try (con;
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getDouble(1);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return 0;
    }
}
