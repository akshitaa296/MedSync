
package dao;

import model.Batch;
import java.time.LocalDate;

public class BatchDAOTest {

    public static void main(String[] args) {

        BatchDAO dao = new BatchDAO();

        // 1. ADD BATCH
        System.out.println("---- ADD BATCH ----");

        Batch batch = new Batch(
                0,
                1,  // Existing medicine ID
                "BATCH-DAO-TEST",
                LocalDate.now().plusDays(180),
                50
        );

        boolean added = dao.addBatch(batch);

        System.out.println("Batch Added: " + added);

        if (!added) {
            System.out.println("Test stopped: batch insertion failed.");
            return;
        }

        // 2. FIND THE NEW BATCH
        System.out.println("\n---- FIND BATCH ----");

        int batchId = -1;

        for (Batch b : dao.getBatchesByMedicineId(1)) {
            if (b.getBatchNo().equals("BATCH-DAO-TEST")) {
                batchId = b.getBatchId();
                break;
            }
        }

        if (batchId == -1) {
            System.out.println("Batch not found!");
            return;
        }

        Batch found = dao.getBatchById(batchId);

        if (found != null) {
            System.out.println("Batch ID: " + found.getBatchId());
            System.out.println("Batch Number: " + found.getBatchNo());
            System.out.println("Medicine ID: " + found.getMedId());
            System.out.println("Quantity: " + found.getQuantity());
            System.out.println("Expiry Date: " + found.getExpiryDate());
        }

        // 3. UPDATE QUANTITY
        System.out.println("\n---- UPDATE BATCH ----");

        boolean updated = dao.updateBatchQuantity(batchId, 75);

        System.out.println("Batch Updated: " + updated);

        // 4. DISPLAY ALL BATCHES FOR MEDICINE
        System.out.println("\n---- ALL MEDICINE BATCHES ----");

        for (Batch b : dao.getBatchesByMedicineId(1)) {
            System.out.println(
                    "Batch ID: " + b.getBatchId() +
                    " | Batch No: " + b.getBatchNo() +
                    " | Quantity: " + b.getQuantity() +
                    " | Expiry: " + b.getExpiryDate()
            );
        }

        // 5. DELETE TEST BATCH
        System.out.println("\n---- DELETE BATCH ----");

        boolean deleted = dao.deleteBatch(batchId);

        System.out.println("Batch Deleted: " + deleted);

        // 6. VERIFY DELETION
        System.out.println("\n---- VERIFY DELETION ----");

        System.out.println(
                "Batch Found: " + (dao.getBatchById(batchId) != null)
        );
    }
}
