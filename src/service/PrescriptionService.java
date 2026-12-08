
package service;

import dao.PrescriptionDAO;
import exceptions.PrescriptionRequiredException;
import java.time.LocalDate;

public class PrescriptionService {

    private final PrescriptionDAO prescriptionDAO = new PrescriptionDAO();

    // CREATE PRESCRIPTION IN MYSQL
    public boolean createPrescription(int patientId, String doctorName,
            LocalDate prescriptionDate, LocalDate expiryDate) {

        return prescriptionDAO.addPrescription(
                patientId, doctorName, prescriptionDate, expiryDate
        );
    }

    // ADD MEDICINE TO PRESCRIPTION
    public boolean addPrescriptionItem(int prescriptionId,
            int medicineId, int prescribedQuantity) {

        return prescriptionDAO.addPrescriptionItem(
                prescriptionId, medicineId, prescribedQuantity
        );
    }

    // VALIDATE PRESCRIPTION FROM MYSQL
    public boolean validatePrescription(int prescriptionId,
            int patientId, int medicineId, int requestedQuantity)
            throws PrescriptionRequiredException {

        boolean valid = prescriptionDAO.validatePrescription(
                prescriptionId,
                patientId,
                medicineId,
                requestedQuantity
        );

        if (!valid) {
            throw new PrescriptionRequiredException(
                    "Invalid prescription! Check patient, prescription status, " +
                    "expiry date, prescribed medicine and remaining quantity."
            );
        }

        return true;
    }

    // UPDATE DISPENSED QUANTITY IN MYSQL
    public boolean updateDispensedQuantity(int prescriptionId,
            int medicineId, int quantity) {

        return prescriptionDAO.updateDispensedQuantity(
                prescriptionId, medicineId, quantity
        );
    }

    // UPDATE PRESCRIPTION STATUS
    public boolean updatePrescriptionStatus(int prescriptionId,
            String status) {

        return prescriptionDAO.updatePrescriptionStatus(
                prescriptionId, status
        );
    }
}
