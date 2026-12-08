
package dao;

import database.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class MedicineDAO {

    public boolean addMedicine(
            String name,
            double price,
            int minStock,
            String medicineType,
            boolean requiresPrescription) {

        String sql = "INSERT INTO medicines "
                + "(name, price, min_stock, medicine_type, requires_prescription) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, name);
            ps.setDouble(2, price);
            ps.setInt(3, minStock);
            ps.setString(4, medicineType);
            ps.setBoolean(5, requiresPrescription);

            int rows = ps.executeUpdate();

            return rows > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
