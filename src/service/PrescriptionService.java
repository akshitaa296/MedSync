
package service;

import dao.PrescriptionDAO;

import java.time.LocalDate;
import java.util.List;

public class PrescriptionService {

    private final PrescriptionDAO prescriptionDAO;

    public PrescriptionService() {
        this.prescriptionDAO = new PrescriptionDAO();
    }

    // CREATE prescription
    public int createPrescription(
            int patientId,
            String doctorName,
            LocalDate prescriptionDate,
            LocalDate expiryDate) {

        if (patientId <= 0
                || doctorName == null
                || doctorName.isBlank()
                || prescriptionDate == null
                || expiryDate == null
                || expiryDate.isBefore(prescriptionDate)
                || prescriptionDate.isAfter(LocalDate.now())) {

            System.out.println("Invalid prescription details.");
            return -1;
        }

        PatientService patientService = new PatientService();

        if (!patientService.patientExists(patientId)) {
            System.out.println("Patient does not exist.");
            return -1;
        }

        return prescriptionDAO.addPrescription(
                patientId, doctorName, prescriptionDate, expiryDate
        );
    }

    // CREATE prescription item
    public boolean addPrescriptionItem(
            int prescriptionId,
            int medicineId,
            int quantity) {

        if (prescriptionId <= 0 || medicineId <= 0 || quantity <= 0) {
            return false;
        }

        return prescriptionDAO.addPrescriptionItem(
                prescriptionId, medicineId, quantity
        );
    }

    // READ all prescriptions
    public void displayAllPrescriptions() {

        List<String> prescriptions =
                prescriptionDAO.getAllPrescriptions();

        if (prescriptions.isEmpty()) {
            System.out.println("No prescriptions found.");
            return;
        }

        for (String prescription : prescriptions) {
            System.out.println(prescription);
        }
    }

    // READ prescriptions by patient
    public void displayPrescriptionsByPatient(int patientId) {

        List<String> prescriptions =
                prescriptionDAO.getPrescriptionsByPatient(patientId);

        if (prescriptions.isEmpty()) {
            System.out.println("No prescriptions found for this patient.");
            return;
        }

        for (String prescription : prescriptions) {
            System.out.println(prescription);
        }
    }

    // VALIDATE prescription
    public boolean validatePrescription(
            int prescriptionId,
            int patientId,
            int medicineId,
            int requestedQuantity) {

        return prescriptionDAO.validatePrescription(
                prescriptionId, patientId, medicineId, requestedQuantity
        );
    }

    // UPDATE dispensed quantity
    public boolean updateDispensedQuantity(
            int prescriptionId,
            int medicineId,
            int quantity) {

        return prescriptionDAO.updateDispensedQuantity(
                prescriptionId, medicineId, quantity
        );
    }

    // UPDATE status
    public boolean updatePrescriptionStatus(
            int prescriptionId,
            String status) {

        return prescriptionDAO.updatePrescriptionStatus(
                prescriptionId, status
        );
    }
}
