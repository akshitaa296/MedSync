
package dao;

import database.DatabaseConnection;
import model.Patient;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class PatientDAO {

    // CREATE: Add patient and return generated database ID
    public int addPatientAndGetId(Patient patient) {

        String sql = "INSERT INTO patients "
                + "(name, phone, email, address) VALUES (?, ?, ?, ?)";

        try (Connection con = DatabaseConnection.getConnection()) {

            if (con == null) {
                return -1;
            }

            try (PreparedStatement ps = con.prepareStatement(
                    sql, Statement.RETURN_GENERATED_KEYS)) {

                ps.setString(1, patient.getName());
                ps.setString(2, patient.getPhone());
                ps.setString(3, patient.getEmail());
                ps.setString(4, patient.getAddress());

                int rows = ps.executeUpdate();

                if (rows == 0) {
                    return -1;
                }

                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        return rs.getInt(1);
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println("Patient insertion failed: " + e.getMessage());
        }

        return -1;
    }

    // Existing method retained for compatibility
    public boolean addPatient(Patient patient) {
        return addPatientAndGetId(patient) > 0;
    }

    // READ: Find patient by ID
    public Patient getPatientById(int patientId) {

        String sql = "SELECT * FROM patients WHERE patient_id = ?";

        try (Connection con = DatabaseConnection.getConnection()) {

            if (con == null) {
                return null;
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, patientId);

                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return createPatient(rs);
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println("Patient search failed: " + e.getMessage());
        }

        return null;
    }

    // READ: Get all patients
    public List<Patient> getAllPatients() {

        List<Patient> patients = new ArrayList<>();

        String sql = "SELECT * FROM patients ORDER BY patient_id";

        try (Connection con = DatabaseConnection.getConnection()) {

            if (con == null) {
                return patients;
            }

            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    patients.add(createPatient(rs));
                }
            }

        } catch (SQLException e) {
            System.out.println("Could not retrieve patients: " + e.getMessage());
        }

        return patients;
    }

    // UPDATE: Update patient details
    public boolean updatePatient(Patient patient) {

        String sql = "UPDATE patients SET name = ?, phone = ?, "
                + "email = ?, address = ? WHERE patient_id = ?";

        try (Connection con = DatabaseConnection.getConnection()) {

            if (con == null) {
                return false;
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, patient.getName());
                ps.setString(2, patient.getPhone());
                ps.setString(3, patient.getEmail());
                ps.setString(4, patient.getAddress());
                ps.setInt(5, patient.getPatientId());

                return ps.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            System.out.println("Patient update failed: " + e.getMessage());
            return false;
        }
    }

    // DELETE: Delete patient
    public boolean deletePatient(int patientId) {

        String sql = "DELETE FROM patients WHERE patient_id = ?";

        try (Connection con = DatabaseConnection.getConnection()) {

            if (con == null) {
                return false;
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, patientId);
                return ps.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            System.out.println(
                    "Could not delete patient. Related prescriptions or sales "
                    + "may exist. " + e.getMessage()
            );
            return false;
        }
    }

    // Convert database row into Patient object
    private Patient createPatient(ResultSet rs) throws SQLException {

        return new Patient(
                rs.getInt("patient_id"),
                rs.getString("name"),
                rs.getString("phone"),
                rs.getString("email"),
                rs.getString("address")
        );
    }
}
