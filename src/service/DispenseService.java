
package service;

import exceptions.OutOfStockException;
import exceptions.PrescriptionRequiredException;
import exceptions.InvalidInputException;
import exceptions.MedicineNotFoundException;

import io.FileLogger;

import model.Medicine;
import model.SaleItem;

import java.util.List;

public class DispenseService {

    private StockService stock;
    private BillingService billing;
    private PrescriptionService prescriptionService;

    public DispenseService(StockService stock, BillingService billing) {

        this.stock = stock;
        this.billing = billing;
        this.prescriptionService = new PrescriptionService();
    }

    // DISPENSE NON-PRESCRIPTION MEDICINES
    public void addToCart(Medicine m, int qty, String rxId)
            throws OutOfStockException,
            PrescriptionRequiredException,
            InvalidInputException,
            MedicineNotFoundException {

        if (m.isRequiresPrescription()) {
            throw new PrescriptionRequiredException(
                    "This medicine requires a valid patient ID " +
                    "and prescription ID."
            );
        }

        List<String> used = stock.dispense(m.getId(), qty);

        billing.addItem(
                new SaleItem(
                        m.getId(),
                        m.getName(),
                        qty,
                        m.getPrice()
                )
        );

        displayFEFO(used);

        FileLogger.log(
                "Dispensed " + qty + " x " + m.getName()
        );
    }

    // DISPENSE PRESCRIPTION MEDICINES
    public void addToCart(Medicine m, int qty,
            int patientId, int prescriptionId)
            throws OutOfStockException,
            PrescriptionRequiredException,
            InvalidInputException,
            MedicineNotFoundException {

        if (m.isRequiresPrescription()) {

            // STEP 1: VALIDATE PRESCRIPTION
            prescriptionService.validatePrescription(
                    prescriptionId,
                    patientId,
                    m.getId(),
                    qty
            );
        }

        // STEP 2: DISPENSE STOCK USING FEFO
        List<String> used = stock.dispense(m.getId(), qty);

        // STEP 3: UPDATE PRESCRIPTION QUANTITY
        if (m.isRequiresPrescription()) {

            boolean updated =
                    prescriptionService.updateDispensedQuantity(
                            prescriptionId,
                            m.getId(),
                            qty
                    );

            if (!updated) {
                throw new IllegalStateException(
                        "Prescription quantity could not be updated."
                );
            }

            // STEP 4: LINK BILL TO PATIENT
            billing.setPatientId(patientId);
        }

        // STEP 5: ADD ITEM TO BILLING CART
        billing.addItem(
                new SaleItem(
                        m.getId(),
                        m.getName(),
                        qty,
                        m.getPrice()
                )
        );

        // STEP 6: DISPLAY FEFO DETAILS
        displayFEFO(used);

        FileLogger.log(
                "Dispensed " + qty + " x " + m.getName()
        );
    }

    // DISPLAY FEFO DETAILS
    private void displayFEFO(List<String> used) {

        for (String line : used) {
            System.out.println("   FEFO: " + line);
        }
    }
}
