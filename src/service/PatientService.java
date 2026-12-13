
package service;

import dao.PatientDAO;
import model.Patient;

import java.util.List;

public class PatientService {

    private final PatientDAO patientDAO;

    public PatientService() {
        this.patientDAO = new PatientDAO();
    }

    // CREATE: Register patient and return generated ID
    public int registerPatient(Patient patient) {

        if (patient == null
                || patient.getName() == null
                || patient.getName().isBlank()
                || patient.getPhone() == null
                || patient.getPhone().isBlank()) {

            return -1;
        }

        return patientDAO.addPatientAndGetId(patient);
    }

    // Existing method retained for compatibility
    public void addPatient(Patient patient) {
        registerPatient(patient);
    }

    // READ: Find patient
    public Patient findPatient(int patientId) {
        return patientDAO.getPatientById(patientId);
    }

    // CHECK: Patient exists in database
    public boolean patientExists(int patientId) {
        return patientDAO.getPatientById(patientId) != null;
    }

    // READ: Get all patients
    public List<Patient> getAllPatients() {
        return patientDAO.getAllPatients();
    }

    // Existing method retained for compatibility
    public void displayAllPatients() {

        List<Patient> patients = getAllPatients();

        if (patients.isEmpty()) {
            System.out.println("No patients found.");
            return;
        }

        for (Patient patient : patients) {
            System.out.println(patient);
        }
    }

    public int getPatientCount() {
        return patientDAO.getAllPatients().size();
    }

    // UPDATE
    public boolean updatePatient(Patient patient) {
        return patientDAO.updatePatient(patient);
    }

    // DELETE
    public boolean deletePatient(int patientId) {
        return patientDAO.deletePatient(patientId);
    }
}
