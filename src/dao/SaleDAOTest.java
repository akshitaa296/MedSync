
package dao;

import java.util.ArrayList;
import java.util.List;

public class SaleDAOTest {

    public static void main(String[] args) {

        SaleDAO dao = new SaleDAO();

        // Create sale items
        List<SaleDAO.SaleLine> items = new ArrayList<>();

        items.add(new SaleDAO.SaleLine(1, 2, 5.00));
        items.add(new SaleDAO.SaleLine(1, 3, 5.00));

        double subtotal = 25.00;
        double gst = 3.00;
        double total = 28.00;

        // CREATE SALE
        System.out.println("---- CREATE SALE ----");

        int saleId = dao.createSale(
                null,
                subtotal,
                gst,
                total,
                items
        );

        System.out.println("Generated Sale ID: " + saleId);

        if (saleId == -1) {
            System.out.println("Sale creation failed!");
            return;
        }

        // READ ALL SALES
        System.out.println("\n---- ALL SALES ----");

        dao.displayAllSales();

        // READ SALE ITEMS
        System.out.println("\n---- SALE ITEMS ----");

        dao.displaySaleItems(saleId);

        // TOTAL REVENUE
        System.out.println("\n---- TOTAL REVENUE ----");

        System.out.println(
                "Total Revenue: Rs. " + dao.getTotalRevenue()
        );
    }
}
