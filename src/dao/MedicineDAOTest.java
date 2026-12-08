
package dao;

import model.Medicine;
import model.Tablet;
import java.util.List;

public class MedicineDAOTest {

    public static void main(String[] args) {

        MedicineDAO dao = new MedicineDAO();

        // 1. CREATE
        System.out.println("---- ADD MEDICINE ----");

        boolean added = dao.addMedicine(
                "DAO Test Medicine", 25.0, 10, "TABLET", false);

        System.out.println("Added: " + added);

        // 2. READ ALL
        System.out.println("\n---- ALL MEDICINES ----");

        List<Medicine> medicines = dao.getAllMedicines();

        for (Medicine medicine : medicines) {
            System.out.println(medicine);
        }

        // Find our test medicine
        Medicine testMedicine = null;

        for (Medicine medicine : medicines) {
            if (medicine.getName().equals("DAO Test Medicine")) {
                testMedicine = medicine;
                break;
            }
        }

        if (testMedicine == null) {
            System.out.println("Test medicine not found!");
            return;
        }

        int id = testMedicine.getId();

        // 3. READ BY ID
        System.out.println("\n---- SEARCH BY ID ----");

        System.out.println(dao.getMedicineById(id));

        // 4. UPDATE
        System.out.println("\n---- UPDATE MEDICINE ----");

        Medicine updated = new Tablet(
                id, "Updated Test Medicine", 30.0, 15, false);

        System.out.println("Updated: " + dao.updateMedicine(updated));

        // 5. DELETE
        System.out.println("\n---- DELETE MEDICINE ----");

        System.out.println("Deleted: " + dao.deleteMedicine(id));

    }
}
