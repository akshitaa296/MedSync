
package util;

import database.DatabaseConnection;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.sql.*;

public class CsvImporter {

    public int importMedicines(String filePath) {

        String sql = "INSERT INTO medicines " +
                "(name, price, min_stock, medicine_type, requires_prescription) " +
                "VALUES (?, ?, ?, ?, ?)";

        Connection con = DatabaseConnection.getConnection();

        if (con == null) return 0;

        int imported = 0;

        try (con;
             BufferedReader reader = new BufferedReader(new FileReader(filePath));
             PreparedStatement ps = con.prepareStatement(sql)) {

            String line;
            boolean header = true;

            while ((line = reader.readLine()) != null) {

                if (header) {
                    header = false;
                    continue;
                }

                if (line.trim().isEmpty()) continue;

                try {
                    String[] data = parseCsvLine(line);

                    if (data.length != 6) {
                        System.out.println("Skipped invalid row: " + line);
                        continue;
                    }

                    String name = data[1].trim();
                    double price = Double.parseDouble(data[2].trim());
                    int minStock = Integer.parseInt(data[3].trim());
                    String type = data[4].trim().toUpperCase();
                    boolean requiresPrescription =
                            Boolean.parseBoolean(data[5].trim());

                    if (name.isEmpty() || price < 0 || minStock < 0 ||
                            !(type.equals("TABLET") ||
                              type.equals("SYRUP") ||
                              type.equals("INJECTION")) ||
                            !(data[5].trim().equalsIgnoreCase("true") ||
                              data[5].trim().equalsIgnoreCase("false"))) {

                        System.out.println("Skipped invalid row: " + line);
                        continue;
                    }

                    ps.setString(1, name);
                    ps.setDouble(2, price);
                    ps.setInt(3, minStock);
                    ps.setString(4, type);
                    ps.setBoolean(5, requiresPrescription);

                    ps.executeUpdate();
                    imported++;

                } catch (Exception e) {
                    System.out.println("Skipped row: " + line +
                            " | Reason: " + e.getMessage());
                }
            }

            System.out.println("Total medicines imported: " + imported);

        } catch (SQLException | IOException e) {
            System.out.println("Import error: " + e.getMessage());
        }

        return imported;
    }

    // Handles commas and quotation marks inside CSV values
    private String[] parseCsvLine(String line) {

        java.util.List<String> values = new java.util.ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean insideQuotes = false;

        for (int i = 0; i < line.length(); i++) {

            char ch = line.charAt(i);

            if (ch == '"') {

                if (insideQuotes && i + 1 < line.length()
                        && line.charAt(i + 1) == '"') {
                    current.append('"');
                    i++;
                } else {
                    insideQuotes = !insideQuotes;
                }

            } else if (ch == ',' && !insideQuotes) {

                values.add(current.toString());
                current.setLength(0);

            } else {
                current.append(ch);
            }
        }

        values.add(current.toString());

        return values.toArray(new String[0]);
    }
}
