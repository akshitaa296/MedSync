
package dao;

import database.DatabaseConnection;
import model.Medicine;
import model.Tablet;
import model.Syrup;
import model.Injection;
import enums.MedicineType;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MedicineDAO {

    // CREATE
    public boolean addMedicine(String name, double price,
            int minStock, String medicineType,
            boolean requiresPrescription) {

        String sql = "INSERT INTO medicines " +
                "(name, price, min_stock, medicine_type, requires_prescription) " +
                "VALUES (?, ?, ?, ?, ?)";

        Connection con = DatabaseConnection.getConnection();
        if (con == null) return false;

        try (con;
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, name);
            ps.setDouble(2, price);
            ps.setInt(3, minStock);
            ps.setString(4, medicineType);
            ps.setBoolean(5, requiresPrescription);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Add medicine error: " + e.getMessage());
            return false;
        }
    }

    // READ BY ID
    public Medicine getMedicineById(int id) {

        String sql = "SELECT * FROM medicines WHERE medicine_id = ?";

        Connection con = DatabaseConnection.getConnection();
        if (con == null) return null;

        try (con;
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return createMedicine(rs);
                }
            }

        } catch (SQLException e) {
            System.out.println("Find medicine error: " + e.getMessage());
        }

        return null;
    }

    // READ ALL
    public List<Medicine> getAllMedicines() {

        List<Medicine> medicines = new ArrayList<>();

        String sql = "SELECT * FROM medicines ORDER BY medicine_id";

        Connection con = DatabaseConnection.getConnection();
        if (con == null) return medicines;

        try (con;
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                medicines.add(createMedicine(rs));
            }

        } catch (SQLException e) {
            System.out.println("Fetch medicines error: " + e.getMessage());
        }

        return medicines;
    }

    // UPDATE
    public boolean updateMedicine(Medicine medicine) {

        String sql = "UPDATE medicines SET name=?, price=?, " +
                "min_stock=?, medicine_type=?, requires_prescription=? " +
                "WHERE medicine_id=?";

        Connection con = DatabaseConnection.getConnection();
        if (con == null) return false;

        try (con;
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, medicine.getName());
            ps.setDouble(2, medicine.getPrice());
            ps.setInt(3, medicine.getMinStock());
            ps.setString(4, medicine.getType().name());
            ps.setBoolean(5, medicine.isRequiresPrescription());
            ps.setInt(6, medicine.getId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Update medicine error: " + e.getMessage());
            return false;
        }
    }

    // DELETE
    public boolean deleteMedicine(int id) {

        String sql = "DELETE FROM medicines WHERE medicine_id = ?";

        Connection con = DatabaseConnection.getConnection();
        if (con == null) return false;

        try (con;
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Delete medicine error: " + e.getMessage());
            return false;
        }
    }

    // CONVERT DATABASE ROW INTO JAVA OBJECT
    private Medicine createMedicine(ResultSet rs) throws SQLException {

        int id = rs.getInt("medicine_id");
        String name = rs.getString("name");
        double price = rs.getDouble("price");
        int minStock = rs.getInt("min_stock");

        MedicineType type = MedicineType.valueOf(
                rs.getString("medicine_type").toUpperCase()
        );

        boolean rx = rs.getBoolean("requires_prescription");

        switch (type) {
            case TABLET:
                return new Tablet(id, name, price, minStock, rx);

            case SYRUP:
                return new Syrup(id, name, price, minStock, rx);

            case INJECTION:
                return new Injection(id, name, price, minStock, rx);

            default:
                throw new SQLException("Unknown medicine type: " + type);
        }
    }


public int addMedicineAndGetId(String name, double price,
        int minStock, String medicineType,
        boolean requiresPrescription) {

    String sql = "INSERT INTO medicines " +
            "(name, price, min_stock, medicine_type, requires_prescription) " +
            "VALUES (?, ?, ?, ?, ?)";

    Connection con = database.DatabaseConnection.getConnection();
    if (con == null) return -1;

    try (con;
         PreparedStatement ps = con.prepareStatement(
                 sql, java.sql.Statement.RETURN_GENERATED_KEYS)) {

        ps.setString(1, name);
        ps.setDouble(2, price);
        ps.setInt(3, minStock);
        ps.setString(4, medicineType);
        ps.setBoolean(5, requiresPrescription);

        ps.executeUpdate();

        try (ResultSet rs = ps.getGeneratedKeys()) {
            if (rs.next()) return rs.getInt(1);
        }

    } catch (SQLException e) {
        System.out.println("Add medicine error: " + e.getMessage());
    }

    return -1;
}

}
