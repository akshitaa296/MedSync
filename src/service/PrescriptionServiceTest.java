
package service;

import java.time.LocalDate;

public class PrescriptionServiceTest {

    public static void main(String[] args) {

        PrescriptionService service = new PrescriptionService();

        // Use patient ID 2 from your existing test data.
        int patientId = 2;

        System.out.println("---- CREATE PRESCRIPTION ----");

        int prescriptionId = service.createPrescription(
                patientId,
                "Dr. Sharma",
                LocalDate.now(),
                LocalDate.now().plusDays(30)
        );

        if (prescriptionId <= 0) {
            System.out.println("Prescription creation failed.");
            return;
        }

        System.out.println("Prescription created!");
        System.out.println("Prescription ID: " + prescriptionId);

        // Medicine ID 1 is Vitamin C in your database.
        int medicineId = 1;

        System.out.println("\n---- ADD PRESCRIPTION ITEM ----");

        boolean added = service.addPrescriptionItem(
                prescriptionId,
                medicineId,
                10
        );

        System.out.println("Item added: " + added);

        System.out.println("\n---- VIEW ALL PRESCRIPTIONS ----");

        service.displayAllPrescriptions();

        System.out.println("\n---- VIEW PATIENT PRESCRIPTIONS ----");

        service.displayPrescriptionsByPatient(patientId);

        System.out.println("\n---- VALIDATION TEST ----");

        System.out.println(
                "Request 5: "
                + service.validatePrescription(
                        prescriptionId, patientId, medicineId, 5)
        );

        System.out.println(
                "Request 15: "
                + service.validatePrescription(
                        prescriptionId, patientId, medicineId, 15)
        );

        System.out.println("\n---- CANCEL PRESCRIPTION ----");

        System.out.println(
                "Cancelled: "
                + service.updatePrescriptionStatus(
                        prescriptionId, "CANCELLED")
        );
    }
}
