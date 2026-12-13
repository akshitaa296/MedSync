
package ui;

import dao.SupplierDAO;
import dao.PurchaseOrderDAO;
import dao.SaleDAO;

import enums.MedicineType;


import io.FileLogger;

import model.Batch;
import model.Medicine;

import service.BillingService;
import service.DispenseService;
import service.StockService;

import util.InputValidator;
import util.CsvImporter;
import util.CsvExporter;

import java.time.LocalDate;
import java.util.List;

public class MenuHandler {

    private final StockService stock;
    private final BillingService billing;
    private final DispenseService dispenseService;

    private final SupplierDAO supplierDAO = new SupplierDAO();
    private final PurchaseOrderDAO orderDAO = new PurchaseOrderDAO();
    private final SaleDAO saleDAO = new SaleDAO();
    private final PatientPrescriptionMenu patientPrescriptionMenu;

    private final CsvImporter csvImporter = new CsvImporter();
    private final CsvExporter csvExporter = new CsvExporter();

    public MenuHandler(StockService stock) {
    this.stock = stock;
    this.billing = new BillingService();
    this.dispenseService = new DispenseService(stock, billing);
    this.patientPrescriptionMenu = new PatientPrescriptionMenu(stock);
}

    // MAIN MENU
    public void start() {

        FileLogger.log("Application started");

        while (true) {

            System.out.println("\n==============================================");
            System.out.println("       MedSync - Hospital Pharmacy");
            System.out.println("==============================================");
            System.out.println("1.  Medicine Management");
            System.out.println("2.  Batch & Stock Management");
            System.out.println("3.  Dispense Medicine & Billing");
            System.out.println("4.  Inventory Reports");
            System.out.println("5.  Supplier Management");
            System.out.println("6.  Purchase Order Management");
            System.out.println("7.  Sales & Revenue Reports");
            System.out.println("8.  CSV Import / Export");
            System.out.println("9.  Patient Management");
            System.out.println("10. Prescription Management");
            System.out.println("11. Exit");
            System.out.println("----------------------------------------------");

            int choice = InputValidator.readInt("Enter choice: ");

            switch (choice) {
                case 1: medicineMenu(); break;
                case 2: batchMenu(); break;
                case 3: dispenseMenu(); break;
                case 4: reportsMenu(); break;
                case 5: supplierMenu(); break;
                case 6: purchaseOrderMenu(); break;
                case 7: salesMenu(); break;
                case 8: csvMenu(); break;

                case 9: patientPrescriptionMenu.patientMenu(); break;

                case 10: patientPrescriptionMenu.prescriptionMenu(); break;
 
                case 11:
                    FileLogger.log("Application closed");
                    System.out.println("Goodbye!");
                    return;

                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    // MEDICINE MENU
    private void medicineMenu() {

        while (true) {

            System.out.println("\n--- MEDICINE MANAGEMENT ---");
            System.out.println("1. Add Medicine");
            System.out.println("2. View All Medicines");
            System.out.println("3. Search Medicine");
            System.out.println("4. Delete Medicine");
            System.out.println("0. Back");

            int choice = InputValidator.readInt("Choice: ");

            switch (choice) {
                case 1: addMedicine(); break;
                case 2: viewMedicines(); break;
                case 3: searchMedicine(); break;
                case 4: deleteMedicine(); break;
                case 0: return;
                default: System.out.println("Invalid choice.");
            }
        }
    }

    private void addMedicine() {

        System.out.println("1. Tablet  2. Syrup  3. Injection");

        int typeChoice =
                InputValidator.readIntInRange("Medicine type: ", 1, 3);

        MedicineType type = MedicineType.values()[typeChoice - 1];

        String name = InputValidator.readNonEmpty("Medicine name: ");
        double price = InputValidator.readPositiveDouble("Price: ");
        int minStock = InputValidator.readPositiveInt("Minimum stock: ");

        boolean rx = InputValidator.readYesNo(
                "Prescription required? (y/n): "
        );

        try {
            Medicine medicine = stock.addMedicine(
                    type, name, price, minStock, rx
            );

            System.out.println("Medicine saved! ID: " + medicine.getId());

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void viewMedicines() {

        List<Medicine> medicines = stock.getAllMedicines();

        if (medicines.isEmpty()) {
            System.out.println("No medicines found.");
            return;
        }

        for (Medicine medicine : medicines) {
            System.out.println(medicine);
        }
    }

    private void searchMedicine() {

        String name = InputValidator.readNonEmpty("Search name: ");

        List<Medicine> results = stock.searchByName(name);

        if (results.isEmpty()) {
            System.out.println("No matching medicine.");
        }

        for (Medicine medicine : results) {
            System.out.println(medicine);
        }
    }

    private void deleteMedicine() {

        int id = InputValidator.readInt("Medicine ID: ");

        try {
            stock.deleteMedicine(id);
            System.out.println("Medicine deleted.");

        } catch (Exception e) {
            System.out.println("Could not delete: " + e.getMessage());
        }
    }

    // BATCH MENU
    private void batchMenu() {

        while (true) {

            System.out.println("\n--- BATCH & STOCK ---");
            System.out.println("1. Add Batch");
            System.out.println("2. View Stock");
            System.out.println("0. Back");

            int choice = InputValidator.readInt("Choice: ");

            switch (choice) {
                case 1: addBatch(); break;
                case 2: viewStock(); break;
                case 0: return;
                default: System.out.println("Invalid choice.");
            }
        }
    }

    private void addBatch() {

        int medicineId = InputValidator.readInt("Medicine ID: ");
        String batchNo = InputValidator.readNonEmpty("Batch number: ");
        LocalDate expiry = InputValidator.readDate("Expiry (yyyy-MM-dd): ");
        int quantity = InputValidator.readPositiveInt("Quantity: ");

        try {
            stock.addBatch(medicineId, batchNo, expiry, quantity);
            System.out.println("Batch added successfully.");

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void viewStock() {

        for (Medicine medicine : stock.getAllMedicines()) {

            try {
                System.out.println("\n" + medicine.getName()
                        + " | Stock: "
                        + stock.getSellableStock(medicine.getId()));

                for (Batch batch : stock.getBatches(medicine.getId())) {
                    System.out.println(batch);
                }

            } catch (Exception e) {
                System.out.println(e.getMessage());
            }
        }
    }

    // DISPENSING AND BILLING
    private void dispenseMenu() {

        System.out.println("\n--- DISPENSE MEDICINE ---");

        while (true) {

            int id = InputValidator.readInt(
                    "Medicine ID (0 to finish): "
            );

            if (id == 0) break;

            try {

                Medicine medicine = stock.findById(id);

                int quantity =
                        InputValidator.readPositiveInt("Quantity: ");

                if (medicine.isRequiresPrescription()) {

                    int patientId =
                            InputValidator.readPositiveInt("Patient ID: ");

                    int prescriptionId =
                            InputValidator.readPositiveInt("Prescription ID: ");

                    dispenseService.addToCart(
                            medicine, quantity, patientId, prescriptionId
                    );

                } else {

                    dispenseService.addToCart(
                            medicine, quantity, (String) null
                    );
                }

                System.out.println("Added to cart.");

            } catch (Exception e) {
                System.out.println("Dispensing failed: " + e.getMessage());
            }
        }

        String receipt = billing.generateReceipt();

        if (receipt == null) {
            System.out.println("No items in cart.");
        } else {
            System.out.println(receipt);
        }
    }

    // INVENTORY REPORTS
    private void reportsMenu() {

        while (true) {

            System.out.println("\n--- INVENTORY REPORTS ---");
            System.out.println("1. Low Stock");
            System.out.println("2. Expiring Batches");
            System.out.println("3. Expired Batches");
            System.out.println("0. Back");

            int choice = InputValidator.readInt("Choice: ");

            switch (choice) {

                case 1:
                    try {
                        List<Medicine> low = stock.getLowStockMedicines();

                        for (Medicine medicine : low) {
                            System.out.println(medicine.getName()
                                    + " | Stock: "
                                    + stock.getSellableStock(medicine.getId()));
                        }

                        if (low.isEmpty()) System.out.println("No low stock.");

                    } catch (Exception e) {
                        System.out.println(e.getMessage());
                    }
                    break;

                case 2:
                    printLines(stock.getExpiringBatchLines(30));
                    break;

                case 3:
                    printLines(stock.getExpiredBatchLines());
                    break;

                case 0:
                    return;

                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    private void printLines(List<String> lines) {

        if (lines.isEmpty()) {
            System.out.println("No records found.");
        }

        for (String line : lines) {
            System.out.println(line);
        }
    }

    // SUPPLIER MANAGEMENT
    private void supplierMenu() {

        while (true) {

            System.out.println("\n--- SUPPLIER MANAGEMENT ---");
            System.out.println("1. Add Supplier");
            System.out.println("2. View All Suppliers");
            System.out.println("3. Search Supplier");
            System.out.println("4. Update Supplier");
            System.out.println("5. Delete Supplier");
            System.out.println("0. Back");

            int choice = InputValidator.readInt("Choice: ");

            switch (choice) {

                case 1: addSupplier(); break;

                case 2:
                    supplierDAO.displayAllSuppliers();
                    break;

                case 3:
                    supplierDAO.displaySupplierById(
                            InputValidator.readInt("Supplier ID: ")
                    );
                    break;

                case 4: updateSupplier(); break;

                case 5:
                    int id = InputValidator.readInt("Supplier ID: ");
                    System.out.println(
                            "Deleted: " + supplierDAO.deleteSupplier(id)
                    );
                    break;

                case 0: return;

                default: System.out.println("Invalid choice.");
            }
        }
    }

    private void addSupplier() {

        String name = InputValidator.readNonEmpty("Supplier name: ");
        String phone = InputValidator.readNonEmpty("Phone: ");
        String email = InputValidator.readLine("Email: ");
        String address = InputValidator.readLine("Address: ");

        int id = supplierDAO.addSupplier(name, phone, email, address);

        System.out.println("Generated Supplier ID: " + id);
    }

    private void updateSupplier() {

        int id = InputValidator.readInt("Supplier ID: ");
        String name = InputValidator.readNonEmpty("New name: ");
        String phone = InputValidator.readNonEmpty("New phone: ");
        String email = InputValidator.readLine("New email: ");
        String address = InputValidator.readLine("New address: ");

        System.out.println(
                "Updated: " + supplierDAO.updateSupplier(
                        id, name, phone, email, address
                )
        );
    }

    // PURCHASE ORDER MANAGEMENT
    private void purchaseOrderMenu() {

        while (true) {

            System.out.println("\n--- PURCHASE ORDER MANAGEMENT ---");
            System.out.println("1. Create Purchase Order");
            System.out.println("2. Add Medicine to Order");
            System.out.println("3. View Purchase Orders");
            System.out.println("4. View Order Items");
            System.out.println("5. Receive Purchase Order");
            System.out.println("0. Back");

            int choice = InputValidator.readInt("Choice: ");

            switch (choice) {
                case 1: createPurchaseOrder(); break;
                case 2: addOrderItem(); break;
                case 3: orderDAO.displayAllPurchaseOrders(); break;

                case 4:
                    orderDAO.displayOrderItems(
                            InputValidator.readInt("Order ID: ")
                    );
                    break;

                case 5: receiveOrder(); break;

                case 0: return;

                default: System.out.println("Invalid choice.");
            }
        }
    }

    private void createPurchaseOrder() {

        int supplierId = InputValidator.readPositiveInt("Supplier ID: ");

        LocalDate delivery = InputValidator.readDate(
                "Expected delivery (yyyy-MM-dd): "
        );

        int id = orderDAO.createPurchaseOrder(supplierId, delivery);

        System.out.println("Generated Purchase Order ID: " + id);
    }

    private void addOrderItem() {

        int orderId = InputValidator.readPositiveInt("Order ID: ");
        int medicineId = InputValidator.readPositiveInt("Medicine ID: ");
        int quantity = InputValidator.readPositiveInt("Quantity: ");
        double price = InputValidator.readPositiveDouble("Unit price: ");

        boolean result = orderDAO.addOrderItem(
                orderId, medicineId, quantity, price
        );

        System.out.println("Order item added: " + result);
    }

    private void receiveOrder() {

        int orderId = InputValidator.readPositiveInt("Order ID: ");

        LocalDate expiry = InputValidator.readDate(
                "Expiry date for received batches (yyyy-MM-dd): "
        );

        boolean result = orderDAO.receivePurchaseOrder(orderId, expiry);

        System.out.println("Order received: " + result);
    }

    // SALES REPORTS
    private void salesMenu() {

        System.out.println("\n--- SALES HISTORY ---");

        saleDAO.displayAllSales();

        System.out.println("\n--- TOTAL REVENUE ---");

        System.out.println(
                "Total Revenue: Rs. " + saleDAO.getTotalRevenue()
        );

        int saleId = InputValidator.readInt(
                "Enter Sale ID to view items (0 to skip): "
        );

        if (saleId > 0) {
            saleDAO.displaySaleItems(saleId);
        }
    }

    // CSV IMPORT / EXPORT
    private void csvMenu() {

        while (true) {

            System.out.println("\n--- CSV IMPORT / EXPORT ---");
            System.out.println("1. Import Medicines from CSV");
            System.out.println("2. Export Medicines to CSV");
            System.out.println("0. Back");

            int choice = InputValidator.readInt("Choice: ");

            switch (choice) {

                case 1: {
                    String path = InputValidator.readNonEmpty(
                            "CSV file path: "
                    );

                    int count = csvImporter.importMedicines(path);

                    System.out.println("Imported records: " + count);
                    break;
                }

                case 2: {
                    String path = InputValidator.readNonEmpty(
                            "Output CSV file path: "
                    );

                    boolean result = csvExporter.exportMedicines(path);

                    System.out.println("Export successful: " + result);
                    break;
                }

                case 0:
                    return;

                default:
                    System.out.println("Invalid choice.");
            }
        }
    }
}
