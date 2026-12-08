
package dao;

import database.DatabaseConnection;
import java.sql.*;
import java.time.LocalDate;

public class PurchaseOrderDAO {

    // CREATE A PURCHASE ORDER
    public int createPurchaseOrder(int supplierId, LocalDate expectedDelivery) {

        String sql = "INSERT INTO purchase_orders " +
                "(supplier_id, expected_delivery) VALUES (?, ?)";

        try (Connection con = DatabaseConnection.getConnection()) {

            if (con == null) return -1;

            try (PreparedStatement ps =
                    con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

                ps.setInt(1, supplierId);
                ps.setDate(2, Date.valueOf(expectedDelivery));

                ps.executeUpdate();

                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        return rs.getInt(1);
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println("Error creating purchase order: " + e.getMessage());
        }

        return -1;
    }

    // ADD MEDICINE TO PURCHASE ORDER
    public boolean addOrderItem(int orderId, int medicineId,
                                int quantity, double unitPrice) {

        if (quantity <= 0 || unitPrice < 0) {
            System.out.println("Invalid quantity or price!");
            return false;
        }

        String checkSql =
                "SELECT status FROM purchase_orders WHERE purchase_order_id = ?";

        String insertSql = "INSERT INTO purchase_order_items " +
                "(purchase_order_id, medicine_id, quantity, unit_price, amount) " +
                "VALUES (?, ?, ?, ?, ?)";

        String updateSql = "UPDATE purchase_orders " +
                "SET total_amount = total_amount + ? " +
                "WHERE purchase_order_id = ? AND status = 'PENDING'";

        try (Connection con = DatabaseConnection.getConnection()) {

            if (con == null) return false;

            con.setAutoCommit(false);

            try {
                // Check whether order exists and is pending
                try (PreparedStatement check = con.prepareStatement(checkSql)) {
                    check.setInt(1, orderId);

                    try (ResultSet rs = check.executeQuery()) {
                        if (!rs.next() || !"PENDING".equals(rs.getString("status"))) {
                            con.rollback();
                            return false;
                        }
                    }
                }

                double amount = quantity * unitPrice;

                // Insert order item
                try (PreparedStatement ps = con.prepareStatement(insertSql)) {
                    ps.setInt(1, orderId);
                    ps.setInt(2, medicineId);
                    ps.setInt(3, quantity);
                    ps.setDouble(4, unitPrice);
                    ps.setDouble(5, amount);
                    ps.executeUpdate();
                }

                // Update purchase order total
                try (PreparedStatement ps = con.prepareStatement(updateSql)) {
                    ps.setDouble(1, amount);
                    ps.setInt(2, orderId);

                    if (ps.executeUpdate() == 0) {
                        con.rollback();
                        return false;
                    }
                }

                con.commit();
                return true;

            } catch (SQLException e) {
                con.rollback();
                throw e;
            } finally {
                con.setAutoCommit(true);
            }

        } catch (SQLException e) {
            System.out.println("Error adding order item: " + e.getMessage());
        }

        return false;
    }

    // DISPLAY ALL PURCHASE ORDERS
    public void displayAllPurchaseOrders() {

        String sql = "SELECT po.purchase_order_id, s.supplier_name, " +
                "po.order_date, po.expected_delivery, po.status, po.total_amount " +
                "FROM purchase_orders po " +
                "JOIN suppliers s ON po.supplier_id = s.supplier_id " +
                "ORDER BY po.purchase_order_id";

        try (Connection con = DatabaseConnection.getConnection()) {

            if (con == null) return;

            try (Statement st = con.createStatement();
                 ResultSet rs = st.executeQuery(sql)) {

                System.out.println("\n------ PURCHASE ORDERS ------");

                while (rs.next()) {
                    System.out.println(
                            "Order ID: " + rs.getInt("purchase_order_id") +
                            " | Supplier: " + rs.getString("supplier_name") +
                            " | Order Date: " + rs.getTimestamp("order_date") +
                            " | Expected Delivery: " + rs.getDate("expected_delivery") +
                            " | Status: " + rs.getString("status") +
                            " | Total: Rs. " + rs.getDouble("total_amount")
                    );
                }
            }

        } catch (SQLException e) {
            System.out.println("Error displaying purchase orders: " + e.getMessage());
        }
    }

    // DISPLAY ITEMS IN A PURCHASE ORDER
    public void displayOrderItems(int orderId) {

        String sql = "SELECT poi.order_item_id, m.name, poi.quantity, " +
                "poi.unit_price, poi.amount " +
                "FROM purchase_order_items poi " +
                "JOIN medicines m ON poi.medicine_id = m.medicine_id " +
                "WHERE poi.purchase_order_id = ?";

        try (Connection con = DatabaseConnection.getConnection()) {

            if (con == null) return;

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, orderId);

                try (ResultSet rs = ps.executeQuery()) {

                    System.out.println("\n------ ORDER ITEMS ------");

                    while (rs.next()) {
                        System.out.println(
                                "Item ID: " + rs.getInt("order_item_id") +
                                " | Medicine: " + rs.getString("name") +
                                " | Quantity: " + rs.getInt("quantity") +
                                " | Unit Price: Rs. " + rs.getDouble("unit_price") +
                                " | Amount: Rs. " + rs.getDouble("amount")
                        );
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println("Error displaying order items: " + e.getMessage());
        }
    }

    // RECEIVE PURCHASE ORDER AND ADD STOCK BATCHES
    // This version applies the same expiry date to all items in the order.
    public boolean receivePurchaseOrder(int orderId, LocalDate expiryDate) {

        String checkSql =
                "SELECT status FROM purchase_orders WHERE purchase_order_id = ?";

        String itemsSql =
                "SELECT order_item_id, medicine_id, quantity " +
                "FROM purchase_order_items WHERE purchase_order_id = ?";

        String batchSql = "INSERT INTO batches " +
                "(medicine_id, batch_no, expiry_date, quantity) " +
                "VALUES (?, ?, ?, ?)";

        String updateSql =
                "UPDATE purchase_orders SET status = 'RECEIVED' " +
                "WHERE purchase_order_id = ? AND status = 'PENDING'";

        try (Connection con = DatabaseConnection.getConnection()) {

            if (con == null) return false;

            con.setAutoCommit(false);

            try {
                // Check order status
                try (PreparedStatement ps = con.prepareStatement(checkSql)) {
                    ps.setInt(1, orderId);

                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next() || !"PENDING".equals(rs.getString("status"))) {
                            con.rollback();
                            return false;
                        }
                    }
                }

                // Read all items and create stock batches
                int itemCount = 0;

                try (PreparedStatement ps = con.prepareStatement(itemsSql)) {
                    ps.setInt(1, orderId);

                    try (ResultSet rs = ps.executeQuery()) {

                        while (rs.next()) {

                            int itemId = rs.getInt("order_item_id");
                            int medicineId = rs.getInt("medicine_id");
                            int quantity = rs.getInt("quantity");

                            String batchNo = "PO-" + orderId + "-" + itemId;

                            try (PreparedStatement batch =
                                    con.prepareStatement(batchSql)) {

                                batch.setInt(1, medicineId);
                                batch.setString(2, batchNo);
                                batch.setDate(3, Date.valueOf(expiryDate));
                                batch.setInt(4, quantity);

                                batch.executeUpdate();
                            }

                            itemCount++;
                        }
                    }
                }

                if (itemCount == 0) {
                    con.rollback();
                    System.out.println("Cannot receive an empty purchase order!");
                    return false;
                }

                // Change order status to RECEIVED
                try (PreparedStatement ps = con.prepareStatement(updateSql)) {
                    ps.setInt(1, orderId);

                    if (ps.executeUpdate() == 0) {
                        con.rollback();
                        return false;
                    }
                }

                con.commit();
                return true;

            } catch (SQLException e) {
                con.rollback();
                throw e;
            } finally {
                con.setAutoCommit(true);
            }

        } catch (SQLException e) {
            System.out.println("Error receiving purchase order: " + e.getMessage());
        }

        return false;
    }
}
