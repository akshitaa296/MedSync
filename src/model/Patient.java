
package model;

public class Patient {

    private int patientId;
    private String name;
    private String phone;
    private String email;
    private String address;

    // Existing constructor retained for compatibility
    public Patient(int patientId, String name, String phone) {
        this(patientId, name, phone, null, null);
    }

    // New constructor with complete patient details
    public Patient(int patientId, String name, String phone,
                   String email, String address) {

        this.patientId = patientId;
        this.name = name;
        this.phone = phone;
        this.email = email;
        this.address = address;
    }

    public int getPatientId() {
        return patientId;
    }

    public String getName() {
        return name;
    }

    public String getPhone() {
        return phone;
    }

    public String getEmail() {
        return email;
    }

    public String getAddress() {
        return address;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    @Override
    public String toString() {
        return "Patient ID: " + patientId
                + " | Name: " + name
                + " | Phone: " + phone
                + " | Email: " + (email == null ? "N/A" : email)
                + " | Address: " + (address == null ? "N/A" : address);
    }
}
