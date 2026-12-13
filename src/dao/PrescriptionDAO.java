
package dao;

import database.DatabaseConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PrescriptionDAO {

    // CREATE: Add prescription and return generated ID
    public int addPrescription(
            int patientId,
            String doctorName,
            LocalDate prescriptionDate,
            LocalDate expiryDate) {

        String sql = "INSERT INTO prescriptions "
                + "(patient_id, doctor_name, prescription_date, expiry_date, status) "
                + "VALUES (?, ?, ?, ?, 'ACTIVE')";

        try (Connection con = DatabaseConnection.getConnection()) {

            if (con == null) return -1;

            try (PreparedStatement ps = con.prepareStatement(
                    sql, Statement.RETURN_GENERATED_KEYS)) {

                ps.setInt(1, patientId);
                ps.setString(2, doctorName);
                ps.setDate(3, Date.valueOf(prescriptionDate));
                ps.setDate(4, Date.valueOf(expiryDate));

                if (ps.executeUpdate() == 0) return -1;

                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) return rs.getInt(1);
                }
            }

        } catch (SQLException e) {
            System.out.println("Prescription creation failed: " + e.getMessage());
        }

        return -1;
    }

    // CREATE: Add medicine to prescription
    public boolean addPrescriptionItem(
            int prescriptionId,
            int medicineId,
            int prescribedQuantity) {

        if (prescribedQuantity <= 0) return false;

        String sql = "INSERT INTO prescription_items "
                + "(prescription_id, medicine_id, prescribed_quantity, dispensed_quantity) "
                + "VALUES (?, ?, ?, 0)";

        try (Connection con = DatabaseConnection.getConnection()) {

            if (con == null) return false;

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, prescriptionId);
                ps.setInt(2, medicineId);
                ps.setInt(3, prescribedQuantity);

                return ps.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            System.out.println("Could not add prescription item: " + e.getMessage());
            return false;
        }
    }

    // READ: Get all prescriptions
    public List<String> getAllPrescriptions() {

        List<String> prescriptions = new ArrayList<>();

        String sql = "SELECT p.prescription_id, p.patient_id, "
                + "pt.name AS patient_name, p.doctor_name, "
                + "p.prescription_date, p.expiry_date, p.status "
                + "FROM prescriptions p "
                + "JOIN patients pt ON p.patient_id = pt.patient_id "
                + "ORDER BY p.prescription_id";

        try (Connection con = DatabaseConnection.getConnection()) {

            if (con == null) return prescriptions;

            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    prescriptions.add(
                            "Prescription ID: " + rs.getInt("prescription_id")
                            + " | Patient ID: " + rs.getInt("patient_id")
                            + " | Patient: " + rs.getString("patient_name")
                            + " | Doctor: " + rs.getString("doctor_name")
                            + " | Date: " + rs.getDate("prescription_date")
                            + " | Expiry: " + rs.getDate("expiry_date")
                            + " | Status: " + rs.getString("status")
                    );
                }
            }

        } catch (SQLException e) {
            System.out.println("Could not retrieve prescriptions: " + e.getMessage());
        }

        return prescriptions;
    }

    // READ: Get prescriptions belonging to one patient
    public List<String> getPrescriptionsByPatient(int patientId) {

        List<String> result = new ArrayList<>();

        String sql = "SELECT prescription_id, doctor_name, "
                + "prescription_date, expiry_date, status "
                + "FROM prescriptions WHERE patient_id = ? "
                + "ORDER BY prescription_id";

        try (Connection con = DatabaseConnection.getConnection()) {

            if (con == null) return result;

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, patientId);

                try (ResultSet rs = ps.executeQuery()) {

                    while (rs.next()) {
                        result.add(
                                "Prescription ID: " + rs.getInt("prescription_id")
                                + " | Doctor: " + rs.getString("doctor_name")
                                + " | Date: " + rs.getDate("prescription_date")
                                + " | Expiry: " + rs.getDate("expiry_date")
                                + " | Status: " + rs.getString("status")
                        );
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println("Could not retrieve patient prescriptions: "
                    + e.getMessage());
        }

        return result;
    }

    // VALIDATE: Check ownership, active status, expiry and quantity
    public boolean validatePrescription(
            int prescriptionId,
            int patientId,
            int medicineId,
            int requestedQuantity) {

        if (requestedQuantity <= 0) return false;

        String sql = "SELECT pi.prescribed_quantity, pi.dispensed_quantity "
                + "FROM prescriptions p "
                + "JOIN prescription_items pi "
                + "ON p.prescription_id = pi.prescription_id "
                + "WHERE p.prescription_id = ? "
                + "AND p.patient_id = ? "
                + "AND pi.medicine_id = ? "
                + "AND p.status = 'ACTIVE' "
                + "AND p.expiry_date >= CURDATE()";

        try (Connection con = DatabaseConnection.getConnection()) {

            if (con == null) return false;

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, prescriptionId);
                ps.setInt(2, patientId);
                ps.setInt(3, medicineId);

                try (ResultSet rs = ps.executeQuery()) {

                    if (rs.next()) {

                        int remaining = rs.getInt("prescribed_quantity")
                                - rs.getInt("dispensed_quantity");

                        return requestedQuantity <= remaining;
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println("Prescription validation failed: " + e.getMessage());
        }

        return false;
    }

    // UPDATE: Increase dispensed quantity safely
    public boolean updateDispensedQuantity(
            int prescriptionId,
            int medicineId,
            int quantity) {

        if (quantity <= 0) return false;

        String sql = "UPDATE prescription_items pi "
                + "JOIN prescriptions p "
                + "ON pi.prescription_id = p.prescription_id "
                + "SET pi.dispensed_quantity = pi.dispensed_quantity + ? "
                + "WHERE pi.prescription_id = ? "
                + "AND pi.medicine_id = ? "
                + "AND p.status = 'ACTIVE' "
                + "AND p.expiry_date >= CURDATE() "
                + "AND pi.dispensed_quantity + ? <= pi.prescribed_quantity";

        try (Connection con = DatabaseConnection.getConnection()) {

            if (con == null) return false;

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, quantity);
                ps.setInt(2, prescriptionId);
                ps.setInt(3, medicineId);
                ps.setInt(4, quantity);

                return ps.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            System.out.println("Prescription quantity update failed: "
                    + e.getMessage());
            return false;
        }
    }

    // UPDATE: Change prescription status
    public boolean updatePrescriptionStatus(
            int prescriptionId,
            String status) {

        if (status == null
                || !(status.equals("ACTIVE")
                || status.equals("CANCELLED")
                || status.equals("COMPLETED"))) {
            return false;
        }

        String sql = "UPDATE prescriptions SET status = ? "
                + "WHERE prescription_id = ?";

        try (Connection con = DatabaseConnection.getConnection()) {

            if (con == null) return false;

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, status);
                ps.setInt(2, prescriptionId);

                return ps.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            System.out.println("Prescription status update failed: "
                    + e.getMessage());
            return false;
        }
    }
}
