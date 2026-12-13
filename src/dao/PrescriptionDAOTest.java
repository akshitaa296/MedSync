
package dao;

import java.time.LocalDate;

public class PrescriptionDAOTest {

    public static void main(String[] args) {

        PrescriptionDAO dao = new PrescriptionDAO();
        PatientDAO patientDAO = new PatientDAO();

        // Create a test patient
        System.out.println("---- CREATE TEST PATIENT ----");

        boolean patientAdded = patientDAO.addPatient(
                new model.Patient(0, "Prescription Test Patient", "9999999999")
        );

        System.out.println("Patient Added: " + patientAdded);

        // Find the newly created patient
        int patientId = -1;

        for (model.Patient p : patientDAO.getAllPatients()) {
            if (p.getName().equals("Prescription Test Patient")
                    && p.getPhone().equals("9999999999")) {
                patientId = p.getPatientId();
                break;
            }
        }

        if (patientId == -1) {
            System.out.println("Patient not found. Test stopped.");
            return;
        }

        // Create prescription
        System.out.println("\n---- ADD PRESCRIPTION ----");

        int prescriptionId = dao.addPrescription(
        patientId,
        "Dr. Sharma",
        LocalDate.now(),
        LocalDate.now().plusDays(30)
);

boolean prescriptionAdded = prescriptionId > 0;

System.out.println("Prescription Added: " + prescriptionAdded);
System.out.println("Prescription ID: " + prescriptionId);
        // Find the new prescription ID
        prescriptionId = getLatestPrescriptionId(patientId);

        if (prescriptionId == -1) {
            System.out.println("Prescription not found. Test stopped.");
            return;
        }

        // Add medicine ID 1 to prescription
        System.out.println("\n---- ADD PRESCRIPTION ITEM ----");

        boolean itemAdded = dao.addPrescriptionItem(
                prescriptionId, 1, 10
        );

        System.out.println("Prescription Item Added: " + itemAdded);

        // Validate valid request
        System.out.println("\n---- VALIDATE PRESCRIPTION ----");

        System.out.println(
                "Valid request (5): "
                + dao.validatePrescription(prescriptionId, patientId, 1, 5)
        );

        // Validate excessive quantity
        System.out.println(
                "Excessive request (15): "
                + dao.validatePrescription(prescriptionId, patientId, 1, 15)
        );

        // Update dispensed quantity
        System.out.println("\n---- UPDATE DISPENSED QUANTITY ----");

        System.out.println(
                "Dispensing 5: "
                + dao.updateDispensedQuantity(prescriptionId, 1, 5)
        );

        // Check remaining quantity
        System.out.println("\n---- CHECK REMAINING QUANTITY ----");

        System.out.println(
                "Request 5: "
                + dao.validatePrescription(prescriptionId, patientId, 1, 5)
        );

        System.out.println(
                "Request 6: "
                + dao.validatePrescription(prescriptionId, patientId, 1, 6)
        );
    }

    
private static int getLatestPrescriptionId(int patientId) {

    String sql = "SELECT prescription_id FROM prescriptions " +
                 "WHERE patient_id = ? " +
                 "ORDER BY prescription_id DESC LIMIT 1";

    java.sql.Connection con =
            database.DatabaseConnection.getConnection();

    if (con == null) {
        return -1;
    }

    try (con;
         java.sql.PreparedStatement ps = con.prepareStatement(sql)) {

        ps.setInt(1, patientId);

        try (java.sql.ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt("prescription_id");
            }
        }

    } catch (java.sql.SQLException e) {
        e.printStackTrace();
    }

    return -1;
}

}  
