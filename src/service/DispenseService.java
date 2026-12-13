
package service;

import exceptions.InvalidInputException;
import exceptions.OutOfStockException;
import exceptions.MedicineNotFoundException;
import model.Medicine;
import model.SaleItem;
import io.FileLogger;

public class DispenseService {

    private final StockService stock;
    private final BillingService billing;

    public DispenseService(StockService stock, BillingService billing) {
        this.stock = stock;
        this.billing = billing;
    }

    public void addToCart(Medicine medicine, int quantity, String rxId)
            throws InvalidInputException {

        if (medicine == null) {
            throw new InvalidInputException("Medicine not found.");
        }

        if (quantity <= 0) {
            throw new InvalidInputException(
                    "Quantity must be greater than zero.");
        }

        if (medicine.isRequiresPrescription()) {
            throw new InvalidInputException(
                    "This medicine requires a valid prescription.");
        }

        SaleItem item = new SaleItem(
                medicine.getId(),
                medicine.getName(),
                quantity,
                medicine.getPrice()
        );

        billing.addDispenseItem(item, false, null, null);
        System.out.println("Medicine added to cart.");
    }

    public void addToCart(Medicine medicine, int quantity,
                          int patientId, int prescriptionId)
            throws InvalidInputException,
                   OutOfStockException,
                   MedicineNotFoundException {

        if (medicine == null) {
            throw new InvalidInputException("Medicine not found.");
        }

        if (quantity <= 0) {
            throw new InvalidInputException(
                    "Quantity must be greater than zero.");
        }

        if (!medicine.isRequiresPrescription()) {
            throw new InvalidInputException(
                    "This medicine does not require a prescription.");
        }

        SaleItem item = new SaleItem(
                medicine.getId(),
                medicine.getName(),
                quantity,
                medicine.getPrice()
        );

        billing.addDispenseItem(
                item, true, patientId, prescriptionId);

        System.out.println("Medicine added to cart.");
    }
}
