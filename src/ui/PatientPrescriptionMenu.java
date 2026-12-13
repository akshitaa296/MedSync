
package ui;

import dao.PatientDAO;
import model.Patient;
import model.Medicine;
import service.PrescriptionService;
import service.StockService;
import util.InputValidator;

import java.time.LocalDate;
import java.util.List;

public class PatientPrescriptionMenu {

    private final PatientDAO patientDAO;
    private final PrescriptionService prescriptionService;
    private final StockService stock;

    public PatientPrescriptionMenu(StockService stock) {
        this.patientDAO = new PatientDAO();
        this.prescriptionService = new PrescriptionService();
        this.stock = stock;
    }

    // ================= PATIENT MANAGEMENT =================

    public void patientMenu() {

        while (true) {
            System.out.println("\n--- PATIENT MANAGEMENT ---");
            System.out.println("1. Add Patient");
            System.out.println("2. View All Patients");
            System.out.println("3. Search Patient");
            System.out.println("4. Update Patient");
            System.out.println("5. Delete Patient");
            System.out.println("0. Back");

            int choice = InputValidator.readInt("Choice: ");

            switch (choice) {
                case 1:
                    addPatient();
                    break;

                case 2:
                    viewAllPatients();
                    break;

                case 3:
                    searchPatient();
                    break;

                case 4:
                    updatePatient();
                    break;

                case 5:
                    deletePatient();
                    break;

                case 0:
                    return;

                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    private void addPatient() {

        System.out.println("\n--- ADD PATIENT ---");

        String name = InputValidator.readNonEmpty("Patient name: ");
        String phone = InputValidator.readNonEmpty("Phone: ");
        String email = InputValidator.readLine("Email (optional): ");
        String address = InputValidator.readLine("Address (optional): ");

        Patient patient = new Patient(
                0, name, phone, email, address
        );

        int id = patientDAO.addPatientAndGetId(patient);

        if (id > 0) {
            System.out.println("Patient registered successfully!");
            System.out.println("Generated Patient ID: " + id);
        } else {
            System.out.println("Patient registration failed.");
        }
    }

    private void viewAllPatients() {

        System.out.println("\n--- ALL PATIENTS ---");

        List<Patient> patients = patientDAO.getAllPatients();

        if (patients.isEmpty()) {
            System.out.println("No patients found.");
            return;
        }

        for (Patient patient : patients) {
            System.out.println(patient);
        }
    }

    private void searchPatient() {

        int id = InputValidator.readPositiveInt("Enter Patient ID: ");

        Patient patient = patientDAO.getPatientById(id);

        if (patient == null) {
            System.out.println("Patient not found.");
        } else {
            System.out.println(patient);
        }
    }

    private void updatePatient() {

        int id = InputValidator.readPositiveInt("Enter Patient ID: ");

        Patient patient = patientDAO.getPatientById(id);

        if (patient == null) {
            System.out.println("Patient not found.");
            return;
        }

        System.out.println("Current details: " + patient);

        String name = InputValidator.readNonEmpty("New name: ");
        String phone = InputValidator.readNonEmpty("New phone: ");
        String email = InputValidator.readLine("New email: ");
        String address = InputValidator.readLine("New address: ");

        patient.setName(name);
        patient.setPhone(phone);
        patient.setEmail(email);
        patient.setAddress(address);

        boolean updated = patientDAO.updatePatient(patient);

        System.out.println("Patient updated: " + updated);
    }

    private void deletePatient() {

        int id = InputValidator.readPositiveInt("Enter Patient ID: ");

        Patient patient = patientDAO.getPatientById(id);

        if (patient == null) {
            System.out.println("Patient not found.");
            return;
        }

        System.out.println(patient);

        boolean deleted = patientDAO.deletePatient(id);

        if (deleted) {
            System.out.println("Patient deleted successfully.");
        } else {
            System.out.println(
                    "Patient could not be deleted. Existing prescriptions "
                    + "or sales may be linked to this patient."
            );
        }
    }

    // ================= PRESCRIPTION MANAGEMENT =================

    public void prescriptionMenu() {

        while (true) {
            System.out.println("\n--- PRESCRIPTION MANAGEMENT ---");
            System.out.println("1. Create Prescription");
            System.out.println("2. Add Medicine to Prescription");
            System.out.println("3. View All Prescriptions");
            System.out.println("4. View Prescriptions by Patient");
            System.out.println("5. Cancel Prescription");
            System.out.println("0. Back");

            int choice = InputValidator.readInt("Choice: ");

            switch (choice) {
                case 1:
                    createPrescription();
                    break;

                case 2:
                    addMedicineToPrescription();
                    break;

                case 3:
                    prescriptionService.displayAllPrescriptions();
                    break;

                case 4:
                    viewPatientPrescriptions();
                    break;

                case 5:
                    cancelPrescription();
                    break;

                case 0:
                    return;

                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    private void createPrescription() {

        System.out.println("\n--- CREATE PRESCRIPTION ---");

        int patientId =
                InputValidator.readPositiveInt("Patient ID: ");

        String doctorName =
                InputValidator.readNonEmpty("Doctor name: ");

        LocalDate prescriptionDate =
                InputValidator.readDate("Prescription date (yyyy-MM-dd): ");

        LocalDate expiryDate =
                InputValidator.readDate("Expiry date (yyyy-MM-dd): ");

        int id = prescriptionService.createPrescription(
                patientId,
                doctorName,
                prescriptionDate,
                expiryDate
        );

        if (id > 0) {
            System.out.println("Prescription created successfully!");
            System.out.println("Generated Prescription ID: " + id);
        } else {
            System.out.println("Prescription creation failed.");
        }
    }

    private void addMedicineToPrescription() {

        System.out.println("\n--- ADD MEDICINE TO PRESCRIPTION ---");

        int prescriptionId =
                InputValidator.readPositiveInt("Prescription ID: ");

        int medicineId =
                InputValidator.readPositiveInt("Medicine ID: ");

        int quantity =
                InputValidator.readPositiveInt("Prescribed quantity: ");

        try {
            Medicine medicine = stock.findById(medicineId);

            if (medicine == null) {
                System.out.println("Medicine not found.");
                return;
            }

            boolean added = prescriptionService.addPrescriptionItem(
                    prescriptionId,
                    medicineId,
                    quantity
            );

            if (added) {
                System.out.println(
                        "Medicine added to prescription successfully!"
                );
            } else {
                System.out.println(
                        "Could not add medicine. Check prescription ID and details."
                );
            }

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void viewPatientPrescriptions() {

        int patientId =
                InputValidator.readPositiveInt("Patient ID: ");

        Patient patient = patientDAO.getPatientById(patientId);

        if (patient == null) {
            System.out.println("Patient not found.");
            return;
        }

        System.out.println("\nPrescriptions for: " + patient.getName());

        prescriptionService.displayPrescriptionsByPatient(patientId);
    }

    private void cancelPrescription() {

        int prescriptionId =
                InputValidator.readPositiveInt("Prescription ID: ");

        boolean cancelled =
                prescriptionService.updatePrescriptionStatus(
                        prescriptionId, "CANCELLED"
                );

        System.out.println("Prescription cancelled: " + cancelled);
    }
}
