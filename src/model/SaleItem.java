
package model;

public class SaleItem {

    private int medicineId;
    private String medicineName;
    private int quantity;
    private double unitPrice;

    // Existing constructor retained for compatibility
    public SaleItem(String medicineName, int quantity, double unitPrice) {
        this(0, medicineName, quantity, unitPrice);
    }

    // Constructor with database medicine ID
    public SaleItem(int medicineId, String medicineName,
                    int quantity, double unitPrice) {

        this.medicineId = medicineId;
        this.medicineName = medicineName;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }

    public int getMedicineId() {
        return medicineId;
    }

    public String getMedicineName() {
        return medicineName;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public double getAmount() {
        return quantity * unitPrice;
    }
}
