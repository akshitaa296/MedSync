
package service;

import dao.PatientDAO;
import model.Patient;
import java.time.LocalDate;

public class PrescriptionServiceTest {

    public static void main(String[] args) {

        PrescriptionService service = new PrescriptionService();
        PatientDAO patientDAO = new PatientDAO();

        // 1. CREATE PATIENT
        System.out.println("---- CREATE PATIENT ----");

        boolean patientAdded = patientDAO.addPatient(
                new Patient(0, "Prescription Service Test", "8888888888")
        );

        System.out.println("Patient Added: " + patientAdded);

        if (!patientAdded) {
            System.out.println("Test stopped: patient creation failed.");
            return;
        }

        // 2. FIND ACTUAL PATIENT ID
        int patientId = -1;

        for (Patient p : patientDAO.getAllPatients()) {

            if (p.getName().equals("Prescription Service Test")
                    && p.getPhone().equals("8888888888")) {

                patientId = p.getPatientId();
                break;
            }
        }

        if (patientId == -1) {
            System.out.println("Patient not found.");
            return;
        }

        System.out.println("Patient ID: " + patientId);

        // 3. CREATE PRESCRIPTION
        System.out.println("\n---- CREATE PRESCRIPTION ----");

        boolean created = service.createPrescription(
                patientId,
                "Dr. Test",
                LocalDate.now(),
                LocalDate.now().plusDays(30)
        );

        System.out.println("Prescription Created: " + created);

        if (!created) return;

        // 4. FIND PRESCRIPTION ID
        int prescriptionId = -1;

        try (java.sql.Connection con =
                database.DatabaseConnection.getConnection()) {

            if (con == null) return;

            String sql = "SELECT MAX(prescription_id) FROM prescriptions " +
                         "WHERE patient_id = ?";

            try (java.sql.PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, patientId);

                try (java.sql.ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        prescriptionId = rs.getInt(1);
                    }
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        if (prescriptionId <= 0) return;

        System.out.println("Prescription ID: " + prescriptionId);

        // 5. ADD PRESCRIPTION ITEM
        System.out.println("\n---- ADD PRESCRIPTION ITEM ----");

        boolean itemAdded = service.addPrescriptionItem(
                prescriptionId, 1, 10
        );

        System.out.println("Item Added: " + itemAdded);

        if (!itemAdded) return;

        // 6. VALIDATE PRESCRIPTION
        System.out.println("\n---- VALIDATE PRESCRIPTION ----");

        try {

            System.out.println("Request 5: " +
                    service.validatePrescription(
                            prescriptionId, patientId, 1, 5
                    ));

            System.out.println("Request 15: " +
                    service.validatePrescription(
                            prescriptionId, patientId, 1, 15
                    ));

        } catch (exceptions.PrescriptionRequiredException e) {

            System.out.println("Validation rejected: " + e.getMessage());
        }
    }
}
