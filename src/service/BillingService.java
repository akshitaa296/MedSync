
package service;

import dao.SaleDAO;
import io.FileLogger;
import model.SaleItem;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

public class BillingService {

    public static final double GST_RATE = 0.12;

    private final LinkedList<SaleItem> cart = new LinkedList<>();
    private final SaleDAO saleDAO = new SaleDAO();

    private int billCounter = 1;
    private Integer patientId = null;

    public void addItem(SaleItem item) {
        cart.add(item);
    }

    // Associate this bill with a patient when applicable
    public void setPatientId(Integer patientId) {
        this.patientId = patientId;
    }

    public String generateReceipt() {

        if (cart.isEmpty()) return null;

        StringBuilder sb = new StringBuilder();
        double subtotal = 0;

        sb.append("\n=========== RECEIPT #")
                .append(billCounter)
                .append(" ===========\n");

        sb.append(String.format(
                "%-20s %4s %10s%n",
                "Item", "Qty", "Amount"
        ));

        for (SaleItem item : cart) {

            sb.append(String.format(
                    "%-20s %4d %10.2f%n",
                    item.getMedicineName(),
                    item.getQuantity(),
                    item.getAmount()
            ));

            subtotal += item.getAmount();
        }

        double gst = subtotal * GST_RATE;
        double total = subtotal + gst;

        sb.append("----------------------------------------\n");

        sb.append(String.format(
                "%-25s %10.2f%n", "Subtotal", subtotal
        ));

        sb.append(String.format(
                "%-25s %10.2f%n", "GST (12%)", gst
        ));

        sb.append(String.format(
                "%-25s %10.2f%n", "TOTAL", total
        ));

        sb.append("========================================\n");

        // Convert cart items into database sale items
        List<SaleDAO.SaleLine> saleLines = new ArrayList<>();

        for (SaleItem item : cart) {

            if (item.getMedicineId() <= 0) {
                System.out.println(
                        "Cannot save bill: medicine ID is missing for "
                                + item.getMedicineName()
                );
                return null;
            }

            saleLines.add(new SaleDAO.SaleLine(
                    item.getMedicineId(),
                    item.getQuantity(),
                    item.getUnitPrice()
            ));
        }

        // Save complete sale in MySQL
        int saleId = saleDAO.createSale(
                patientId,
                subtotal,
                gst,
                total,
                saleLines
        );

        if (saleId == -1) {
            System.out.println(
                    "Bill could not be saved to database. Cart retained."
            );
            return null;
        }

        sb.append("Database Sale ID: ").append(saleId).append("\n");

        FileLogger.log(
                "Bill #" + billCounter +
                " saved to database. Sale ID: " + saleId +
                ", total Rs. " + String.format("%.2f", total)
        );

        cart.clear();
        patientId = null;
        billCounter++;

        return sb.toString();
    }
}
