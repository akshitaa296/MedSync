
package dao;

public class SupplierDAOTest {

    public static void main(String[] args) {

        SupplierDAO dao = new SupplierDAO();

        // 1. ADD SUPPLIER
        System.out.println("---- ADD SUPPLIER ----");

        int supplierId = dao.addSupplier(
                "MedLife Distributors",
                "9876543210",
                "medlife@gmail.com",
                "Chandigarh, India"
        );

        System.out.println("Generated Supplier ID: " + supplierId);

        if (supplierId == -1) {
            System.out.println("Supplier test stopped because insertion failed.");
            return;
        }

        // 2. DISPLAY SUPPLIER
        System.out.println("\n---- FIND SUPPLIER ----");
        dao.displaySupplierById(supplierId);

        // 3. UPDATE SUPPLIER
        System.out.println("\n---- UPDATE SUPPLIER ----");

        boolean updated = dao.updateSupplier(
                supplierId,
                "MedLife Updated Distributors",
                "9999999999",
                "updated@gmail.com",
                "Mohali, India"
        );

        System.out.println("Supplier Updated: " + updated);

        // 4. DISPLAY ALL SUPPLIERS
        System.out.println("\n---- ALL SUPPLIERS ----");
        dao.displayAllSuppliers();

        // 5. DELETE SUPPLIER
        System.out.println("\n---- DELETE SUPPLIER ----");

        boolean deleted = dao.deleteSupplier(supplierId);

        System.out.println("Supplier Deleted: " + deleted);

        // 6. VERIFY DELETION
        System.out.println("\n---- VERIFY DELETION ----");
        dao.displaySupplierById(supplierId);
    }
}
