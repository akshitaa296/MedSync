
package service;

import dao.DispenseDAO;
import io.FileLogger;
import model.SaleItem;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Objects;

public class BillingService {

    public static final double GST_RATE = 0.12;

    private static class CartEntry {
        SaleItem item;
        boolean requiresPrescription;
        Integer patientId;
        Integer prescriptionId;

        CartEntry(SaleItem item, boolean requiresPrescription,
                  Integer patientId, Integer prescriptionId) {
            this.item = item;
            this.requiresPrescription = requiresPrescription;
            this.patientId = patientId;
            this.prescriptionId = prescriptionId;
        }
    }

    private final LinkedList<CartEntry> cart = new LinkedList<>();
    private final DispenseDAO dispenseDAO = new DispenseDAO();

    private int billCounter = 1;
    private Integer patientId = null;

    public void addItem(SaleItem item) {
        addDispenseItem(item, false, null, null);
    }

    public void addDispenseItem(
            SaleItem item,
            boolean requiresPrescription,
            Integer patientId,
            Integer prescriptionId) {

        if (item == null || item.getMedicineId() <= 0
                || item.getQuantity() <= 0) {
            throw new IllegalArgumentException("Invalid sale item.");
        }

        if (requiresPrescription &&
                (patientId == null || prescriptionId == null)) {
            throw new IllegalArgumentException(
                    "Patient and prescription are required.");
        }

        if (requiresPrescription) {
            if (this.patientId != null &&
                    !this.patientId.equals(patientId)) {
                throw new IllegalArgumentException(
                        "One bill cannot contain multiple patients.");
            }
            this.patientId = patientId;
        }

        // Merge duplicate medicine entries instead of adding twice.
        for (CartEntry entry : cart) {
            if (entry.item.getMedicineId() == item.getMedicineId()
                    && entry.requiresPrescription == requiresPrescription
                    && Objects.equals(entry.patientId, patientId)
                    && Objects.equals(entry.prescriptionId, prescriptionId)) {

                int newQuantity =
                        entry.item.getQuantity() + item.getQuantity();

                entry.item = new SaleItem(
                        item.getMedicineId(),
                        item.getMedicineName(),
                        newQuantity,
                        item.getUnitPrice()
                );
                return;
            }
        }

        cart.add(new CartEntry(
                item, requiresPrescription, patientId, prescriptionId));
    }

    public void setPatientId(Integer patientId) {
        this.patientId = patientId;
    }

    public String generateReceipt() {

        if (cart.isEmpty()) {
            return null;
        }

        List<DispenseDAO.DispenseLine> lines = new ArrayList<>();

        for (CartEntry entry : cart) {
            lines.add(new DispenseDAO.DispenseLine(
                    entry.item.getMedicineId(),
                    entry.item.getQuantity(),
                    entry.item.getUnitPrice(),
                    entry.requiresPrescription,
                    entry.patientId,
                    entry.prescriptionId
            ));
        }

        try {
            DispenseDAO.SaleResult result =
                    dispenseDAO.completeSale(patientId, lines, GST_RATE);

            StringBuilder receipt = new StringBuilder();

            receipt.append("\n========== MEDSYNC BILL ==========\n");
            receipt.append("Bill No: ").append(billCounter).append("\n");
            receipt.append("Sale ID: ").append(result.saleId).append("\n");
            receipt.append("----------------------------------\n");

            for (CartEntry entry : cart) {
                SaleItem item = entry.item;

                receipt.append(item.getMedicineName())
                        .append(" x ").append(item.getQuantity())
                        .append(" = Rs. ")
                        .append(String.format("%.2f", item.getAmount()))
                        .append("\n");
            }

            receipt.append("----------------------------------\n");
            receipt.append(String.format(
                    "Subtotal: Rs. %.2f%n", result.subtotal));
            receipt.append(String.format(
                    "GST (12%%): Rs. %.2f%n", result.gst));
            receipt.append(String.format(
                    "Total: Rs. %.2f%n", result.total));

            receipt.append("\nStock deducted (FEFO):\n");

            for (String detail : result.batchDetails) {
                receipt.append(detail).append("\n");
            }

            receipt.append("==================================\n");

            FileLogger.log("Sale completed. Sale ID: " + result.saleId);

            cart.clear();
            patientId = null;
            billCounter++;

            return receipt.toString();

        } catch (SQLException | IllegalArgumentException e) {
            System.out.println("Checkout failed: " + e.getMessage());
            return null;
        }
    }
}
