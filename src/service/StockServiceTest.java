
package service;

import enums.MedicineType;
import model.Medicine;
import model.Batch;

import java.time.LocalDate;

public class StockServiceTest {

    public static void main(String[] args) throws Exception {

        StockService stock = new StockService();

        System.out.println("---- ADD MEDICINE ----");

        Medicine medicine = stock.addMedicine(
                MedicineType.TABLET,
                "Stock Test Medicine",
                10.0,
                5,
                false
        );

        int medicineId = medicine.getId();

        System.out.println("Medicine ID: " + medicineId);
        System.out.println("Medicine Name: " + medicine.getName());

        System.out.println("\n---- ADD BATCHES ----");

        stock.addBatch(
                medicineId,
                "STOCK-BATCH-1",
                LocalDate.now().plusDays(100),
                20
        );

        stock.addBatch(
                medicineId,
                "STOCK-BATCH-2",
                LocalDate.now().plusDays(200),
                30
        );

        System.out.println("Two batches added!");

        System.out.println("\n---- STOCK BEFORE DISPENSING ----");

        System.out.println(
                "Available Stock: " + stock.getSellableStock(medicineId)
        );

        System.out.println("\n---- FEFO DISPENSING ----");

        for (String used : stock.dispense(medicineId, 25)) {
            System.out.println(used);
        }

        System.out.println("\n---- STOCK AFTER DISPENSING ----");

        System.out.println(
                "Available Stock: " + stock.getSellableStock(medicineId)
        );

        System.out.println("\n---- DATABASE BATCH QUANTITIES ----");

        for (Batch batch : stock.getBatches(medicineId)) {
            System.out.println(batch);
        }

        System.out.println("\nStock test completed!");
    }
}
