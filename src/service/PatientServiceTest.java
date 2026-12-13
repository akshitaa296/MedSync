
package service;

import model.Patient;

public class PatientServiceTest {

    public static void main(String[] args) {

        PatientService service = new PatientService();

        // CREATE
        System.out.println("---- ADD PATIENT ----");

        Patient patient = new Patient(
                0,
                "MedSync Demo Patient",
                "9999999999",
                "demo@gmail.com",
                "Chandigarh"
        );

        int id = service.registerPatient(patient);

        if (id <= 0) {
            System.out.println("Patient registration failed.");
            return;
        }

        System.out.println("Patient registered successfully!");
        System.out.println("Generated Patient ID: " + id);

        // READ
        System.out.println("\n---- SEARCH PATIENT ----");

        Patient found = service.findPatient(id);
        System.out.println(found);

        // READ ALL
        System.out.println("\n---- ALL PATIENTS ----");

        service.displayAllPatients();

        // UPDATE
        System.out.println("\n---- UPDATE PATIENT ----");

        Patient updated = new Patient(
                id,
                "Updated MedSync Patient",
                "9999999998",
                "updated@gmail.com",
                "Mohali"
        );

        System.out.println(
                "Updated: " + service.updatePatient(updated)
        );

        System.out.println(service.findPatient(id));

        // DELETE
        System.out.println("\n---- DELETE TEST PATIENT ----");

        System.out.println(
                "Deleted: " + service.deletePatient(id)
        );
    }
}
