
package dao;

import database.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

public class PrescriptionDAO {

    // CREATE: Add a prescription
    public boolean addPrescription(
            int patientId,
            String doctorName,
            LocalDate prescriptionDate,
            LocalDate expiryDate) {

        String sql = "INSERT INTO prescriptions "
                + "(patient_id, doctor_name, prescription_date, expiry_date) "
                + "VALUES (?, ?, ?, ?)";

        Connection con = DatabaseConnection.getConnection();

        if (con == null) return false;

        try (con;
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, patientId);
            ps.setString(2, doctorName);
            ps.setDate(3, java.sql.Date.valueOf(prescriptionDate));
            ps.setDate(4, java.sql.Date.valueOf(expiryDate));

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // CREATE: Add a medicine to a prescription
    public boolean addPrescriptionItem(
            int prescriptionId,
            int medicineId,
            int prescribedQuantity) {

        if (prescribedQuantity <= 0) return false;

        String sql = "INSERT INTO prescription_items "
                + "(prescription_id, medicine_id, prescribed_quantity) "
                + "VALUES (?, ?, ?)";

        Connection con = DatabaseConnection.getConnection();

        if (con == null) return false;

        try (con;
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, prescriptionId);
            ps.setInt(2, medicineId);
            ps.setInt(3, prescribedQuantity);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // READ: Verify prescription before dispensing
    public boolean validatePrescription(
            int prescriptionId,
            int patientId,
            int medicineId,
            int requestedQuantity) {

        String sql =
                "SELECT pi.prescribed_quantity, pi.dispensed_quantity "
              + "FROM prescriptions p "
              + "JOIN prescription_items pi "
              + "ON p.prescription_id = pi.prescription_id "
              + "WHERE p.prescription_id = ? "
              + "AND p.patient_id = ? "
              + "AND pi.medicine_id = ? "
              + "AND p.status = 'ACTIVE' "
              + "AND p.expiry_date >= CURDATE()";

        Connection con = DatabaseConnection.getConnection();

        if (con == null) return false;

        try (con;
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, prescriptionId);
            ps.setInt(2, patientId);
            ps.setInt(3, medicineId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    int prescribed = rs.getInt("prescribed_quantity");
                    int dispensed = rs.getInt("dispensed_quantity");

                    int remaining = prescribed - dispensed;

                    return requestedQuantity > 0
                            && requestedQuantity <= remaining;
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    // UPDATE: Record quantity dispensed
    public boolean updateDispensedQuantity(
            int prescriptionId,
            int medicineId,
            int quantity) {

        if (quantity <= 0) return false;

        String sql =
                "UPDATE prescription_items "
              + "SET dispensed_quantity = dispensed_quantity + ? "
              + "WHERE prescription_id = ? "
              + "AND medicine_id = ? "
              + "AND dispensed_quantity + ? <= prescribed_quantity";

        Connection con = DatabaseConnection.getConnection();

        if (con == null) return false;

        try (con;
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, quantity);
            ps.setInt(2, prescriptionId);
            ps.setInt(3, medicineId);
            ps.setInt(4, quantity);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // UPDATE: Change prescription status
    public boolean updatePrescriptionStatus(
            int prescriptionId,
            String status) {

        if (!status.equals("ACTIVE")
                && !status.equals("CANCELLED")
                && !status.equals("COMPLETED")) {
            return false;
        }

        String sql = "UPDATE prescriptions SET status = ? "
                + "WHERE prescription_id = ?";

        Connection con = DatabaseConnection.getConnection();

        if (con == null) return false;

        try (con;
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, status);
            ps.setInt(2, prescriptionId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
