
package dao;

import java.time.LocalDate;

public class PurchaseOrderDAOTest {

    public static void main(String[] args) {

        SupplierDAO supplierDAO = new SupplierDAO();
        PurchaseOrderDAO orderDAO = new PurchaseOrderDAO();
        BatchDAO batchDAO = new BatchDAO();

        // 1. CREATE A SUPPLIER
        System.out.println("---- CREATE SUPPLIER ----");

        int supplierId = supplierDAO.addSupplier(
                "HealthCare Distributors",
                "9876501234",
                "healthcare@gmail.com",
                "Chandigarh, India"
        );

        System.out.println("Supplier ID: " + supplierId);

        if (supplierId == -1) {
            System.out.println("Test stopped: supplier creation failed.");
            return;
        }

        // 2. CREATE PURCHASE ORDER
        System.out.println("\n---- CREATE PURCHASE ORDER ----");

        int orderId = orderDAO.createPurchaseOrder(
                supplierId,
                LocalDate.now().plusDays(7)
        );

        System.out.println("Purchase Order ID: " + orderId);

        if (orderId == -1) {
            System.out.println("Test stopped: order creation failed.");
            return;
        }

        // 3. ADD MEDICINE TO ORDER
        System.out.println("\n---- ADD ORDER ITEM ----");

        boolean itemAdded = orderDAO.addOrderItem(
                orderId,
                1,      // Existing Vitamin C medicine ID
                20,     // Quantity
                5.00    // Unit price
        );

        System.out.println("Order Item Added: " + itemAdded);

        if (!itemAdded) {
            System.out.println("Test stopped: order item could not be added.");
            return;
        }

        // 4. DISPLAY ORDER AND ITEMS
        System.out.println("\n---- PURCHASE ORDER DETAILS ----");

        orderDAO.displayAllPurchaseOrders();
        orderDAO.displayOrderItems(orderId);

        // 5. RECEIVE PURCHASE ORDER
        System.out.println("\n---- RECEIVE PURCHASE ORDER ----");

        boolean received = orderDAO.receivePurchaseOrder(
                orderId,
                LocalDate.now().plusMonths(12)
        );

        System.out.println("Purchase Order Received: " + received);

        // 6. VERIFY NEW STOCK BATCH
        System.out.println("\n---- VERIFY NEW STOCK ----");

        batchDAO.getBatchesByMedicineId(1).forEach(batch -> {
            System.out.println(
                    "Batch: " + batch.getBatchNo() +
                    " | Quantity: " + batch.getQuantity() +
                    " | Expiry: " + batch.getExpiryDate()
            );
        });

        // 7. VERIFY FINAL ORDER STATUS
        System.out.println("\n---- FINAL PURCHASE ORDER ----");
        orderDAO.displayAllPurchaseOrders();

        // 8. TRY RECEIVING AGAIN
        System.out.println("\n---- PREVENT DUPLICATE RECEIVING ----");

        boolean receivedAgain = orderDAO.receivePurchaseOrder(
                orderId,
                LocalDate.now().plusMonths(12)
        );

        System.out.println("Received Again: " + receivedAgain);
    }
}
