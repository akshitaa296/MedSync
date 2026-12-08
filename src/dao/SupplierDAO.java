
package dao;

import database.DatabaseConnection;
import java.sql.*;

public class SupplierDAO {

    // ADD SUPPLIER
    public int addSupplier(String name, String phone,
                           String email, String address) {

        String sql = "INSERT INTO suppliers " +
                "(supplier_name, phone, email, address) " +
                "VALUES (?, ?, ?, ?)";

        try (Connection con = DatabaseConnection.getConnection()) {

            if (con == null) return -1;

            try (PreparedStatement ps =
                    con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

                ps.setString(1, name);
                ps.setString(2, phone);
                ps.setString(3, email);
                ps.setString(4, address);

                ps.executeUpdate();

                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        return rs.getInt(1);
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println("Error adding supplier: " + e.getMessage());
        }

        return -1;
    }

    // DISPLAY ALL SUPPLIERS
    public void displayAllSuppliers() {

        String sql = "SELECT * FROM suppliers";

        try (Connection con = DatabaseConnection.getConnection()) {

            if (con == null) return;

            try (Statement st = con.createStatement();
                 ResultSet rs = st.executeQuery(sql)) {

                System.out.println("\n------ SUPPLIER LIST ------");

                while (rs.next()) {
                    System.out.println(
                            "ID: " + rs.getInt("supplier_id") +
                            " | Name: " + rs.getString("supplier_name") +
                            " | Phone: " + rs.getString("phone") +
                            " | Email: " + rs.getString("email") +
                            " | Address: " + rs.getString("address")
                    );
                }
            }

        } catch (SQLException e) {
            System.out.println("Error displaying suppliers: " + e.getMessage());
        }
    }

    // DISPLAY SUPPLIER BY ID
    public void displaySupplierById(int supplierId) {

        String sql = "SELECT * FROM suppliers WHERE supplier_id = ?";

        try (Connection con = DatabaseConnection.getConnection()) {

            if (con == null) return;

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, supplierId);

                try (ResultSet rs = ps.executeQuery()) {

                    if (rs.next()) {
                        System.out.println("\n------ SUPPLIER DETAILS ------");
                        System.out.println("ID: " + rs.getInt("supplier_id"));
                        System.out.println("Name: " + rs.getString("supplier_name"));
                        System.out.println("Phone: " + rs.getString("phone"));
                        System.out.println("Email: " + rs.getString("email"));
                        System.out.println("Address: " + rs.getString("address"));
                    } else {
                        System.out.println("Supplier not found!");
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println("Error finding supplier: " + e.getMessage());
        }
    }

    // UPDATE SUPPLIER
    public boolean updateSupplier(int supplierId, String name,
                                  String phone, String email,
                                  String address) {

        String sql = "UPDATE suppliers SET supplier_name = ?, " +
                "phone = ?, email = ?, address = ? " +
                "WHERE supplier_id = ?";

        try (Connection con = DatabaseConnection.getConnection()) {

            if (con == null) return false;

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, name);
                ps.setString(2, phone);
                ps.setString(3, email);
                ps.setString(4, address);
                ps.setInt(5, supplierId);

                return ps.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            System.out.println("Error updating supplier: " + e.getMessage());
        }

        return false;
    }

    // DELETE SUPPLIER
    public boolean deleteSupplier(int supplierId) {

        String sql = "DELETE FROM suppliers WHERE supplier_id = ?";

        try (Connection con = DatabaseConnection.getConnection()) {

            if (con == null) return false;

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, supplierId);

                return ps.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            System.out.println("Error deleting supplier: " + e.getMessage());
        }

        return false;
    }
}
