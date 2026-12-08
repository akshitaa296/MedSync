
package dao;

import model.Patient;
import java.util.List;

public class PatientDAOTest {

    public static void main(String[] args) {

        PatientDAO dao = new PatientDAO();

        // CREATE
        System.out.println("---- ADD PATIENT ----");

        Patient patient = new Patient(
                0, "DAO Test Patient", "9876543210"
        );

        boolean added = dao.addPatient(patient);
        System.out.println("Patient Added: " + added);

        // READ ALL
        System.out.println("\n---- ALL PATIENTS ----");

        List<Patient> patients = dao.getAllPatients();

        for (Patient p : patients) {
            System.out.println(p);
        }

        // Find the test patient
        Patient testPatient = null;

        for (Patient p : patients) {
            if (p.getName().equals("DAO Test Patient")
                    && p.getPhone().equals("9876543210")) {
                testPatient = p;
            }
        }

        if (testPatient == null) {
            System.out.println("Test patient not found!");
            return;
        }

        int id = testPatient.getPatientId();

        // READ BY ID
        System.out.println("\n---- SEARCH BY ID ----");

        System.out.println(dao.getPatientById(id));

        // UPDATE
        System.out.println("\n---- UPDATE PATIENT ----");

        Patient updatedPatient = new Patient(
                id, "Updated Test Patient", "9876543211"
        );

        System.out.println(
                "Patient Updated: " + dao.updatePatient(updatedPatient)
        );

        // VERIFY UPDATE
        System.out.println("\n---- VERIFY UPDATE ----");

        System.out.println(dao.getPatientById(id));

        // DELETE
        System.out.println("\n---- DELETE PATIENT ----");

        System.out.println("Patient Deleted: " + dao.deletePatient(id));
    }
}
