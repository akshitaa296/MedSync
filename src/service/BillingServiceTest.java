
package service;

import model.SaleItem;

public class BillingServiceTest {

    public static void main(String[] args) {

        BillingService billing = new BillingService();

        System.out.println("---- ADD ITEMS TO BILL ----");

        billing.addItem(new SaleItem(
                1, "Vitamin C", 2, 5.00
        ));

        billing.addItem(new SaleItem(
                1, "Vitamin C", 3, 5.00
        ));

        System.out.println("Items added successfully!");

        System.out.println("\n---- GENERATE RECEIPT ----");

        String receipt = billing.generateReceipt();

        if (receipt != null) {
            System.out.println(receipt);
        } else {
            System.out.println("Receipt generation failed.");
        }

        System.out.println("\n---- VERIFY SALES IN DATABASE ----");

        dao.SaleDAO saleDAO = new dao.SaleDAO();

        saleDAO.displayAllSales();

        System.out.println("\n---- TOTAL REVENUE ----");

        System.out.println(
                "Total Revenue: Rs. " + saleDAO.getTotalRevenue()
        );
    }
}
