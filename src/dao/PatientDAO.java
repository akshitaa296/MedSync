
package dao;

import database.DatabaseConnection;
import model.Patient;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PatientDAO {

    // CREATE: Add patient
    public boolean addPatient(Patient patient) {

        String sql = "INSERT INTO patients (name, phone) VALUES (?, ?)";

        Connection con = DatabaseConnection.getConnection();

        if (con == null) return false;

        try (con;
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, patient.getName());
            ps.setString(2, patient.getPhone());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // READ: Find patient by ID
    public Patient getPatientById(int patientId) {

        String sql = "SELECT * FROM patients WHERE patient_id = ?";

        Connection con = DatabaseConnection.getConnection();

        if (con == null) return null;

        try (con;
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, patientId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return createPatient(rs);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    // READ: Get all patients
    public List<Patient> getAllPatients() {

        List<Patient> patients = new ArrayList<>();

        String sql = "SELECT * FROM patients";

        Connection con = DatabaseConnection.getConnection();

        if (con == null) return patients;

        try (con;
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                patients.add(createPatient(rs));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return patients;
    }

    // UPDATE: Update patient details
    public boolean updatePatient(Patient patient) {

        String sql = "UPDATE patients SET name = ?, phone = ? "
                   + "WHERE patient_id = ?";

        Connection con = DatabaseConnection.getConnection();

        if (con == null) return false;

        try (con;
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, patient.getName());
            ps.setString(2, patient.getPhone());
            ps.setInt(3, patient.getPatientId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // DELETE: Delete patient by ID
    public boolean deletePatient(int patientId) {

        String sql = "DELETE FROM patients WHERE patient_id = ?";

        Connection con = DatabaseConnection.getConnection();

        if (con == null) return false;

        try (con;
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, patientId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Could not delete patient. "
                    + "The patient may have related prescriptions or sales.");
            e.printStackTrace();
            return false;
        }
    }

    // Convert database row into Patient object
    private Patient createPatient(ResultSet rs) throws SQLException {

        return new Patient(
                rs.getInt("patient_id"),
                rs.getString("name"),
                rs.getString("phone")
        );
    }
}
