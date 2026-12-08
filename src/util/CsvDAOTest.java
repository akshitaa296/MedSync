
package util;

import java.io.FileWriter;
import java.io.IOException;

public class CsvDAOTest {

    public static void main(String[] args) {

        CsvImporter importer = new CsvImporter();
        CsvExporter exporter = new CsvExporter();

        String inputFile = "medicines_import_test.csv";
        String outputFile = "medicines_export.csv";

        // 1. CREATE A SAMPLE CSV FILE
        System.out.println("---- CREATE CSV FILE ----");

        try (FileWriter writer = new FileWriter(inputFile)) {

            writer.write("medicine_id,name,price,min_stock," +
                    "medicine_type,requires_prescription\n");

            writer.write("0,\"CSV Test, Vitamin\",12.50,10,TABLET,false\n");
            writer.write("0,CSV Test Syrup,45.00,5,SYRUP,true\n");

            System.out.println("Sample CSV created!");

        } catch (IOException e) {
            System.out.println("File creation error: " + e.getMessage());
            return;
        }

        // 2. IMPORT MEDICINES
        System.out.println("\n---- IMPORT MEDICINES ----");

        int imported = importer.importMedicines(inputFile);

        System.out.println("Imported records: " + imported);

        // 3. EXPORT MEDICINES
        System.out.println("\n---- EXPORT MEDICINES ----");

        boolean exported = exporter.exportMedicines(outputFile);

        System.out.println("Export successful: " + exported);

        System.out.println("\nCSV test completed!");
        System.out.println("Check these files in your project folder:");
        System.out.println(inputFile);
        System.out.println(outputFile);
    }
}
