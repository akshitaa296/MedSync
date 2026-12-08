
package util;

import database.DatabaseConnection;
import java.io.FileWriter;
import java.io.IOException;
import java.sql.*;

public class CsvExporter {

    public boolean exportMedicines(String filePath) {

        String sql = "SELECT medicine_id, name, price, min_stock, " +
                "medicine_type, requires_prescription FROM medicines";

        try (Connection con = DatabaseConnection.getConnection()) {

            if (con == null) return false;

            try (Statement st = con.createStatement();
                 ResultSet rs = st.executeQuery(sql);
                 FileWriter writer = new FileWriter(filePath)) {

                writer.write("medicine_id,name,price,min_stock," +
                        "medicine_type,requires_prescription\n");

                while (rs.next()) {

                    writer.write(
                            rs.getInt("medicine_id") + "," +
                            escape(rs.getString("name")) + "," +
                            rs.getBigDecimal("price") + "," +
                            rs.getInt("min_stock") + "," +
                            escape(rs.getString("medicine_type")) + "," +
                            rs.getBoolean("requires_prescription") + "\n"
                    );
                }

                System.out.println("Medicines exported successfully!");
                return true;
            }

        } catch (SQLException | IOException e) {
            System.out.println("Export error: " + e.getMessage());
        }

        return false;
    }

    private String escape(String value) {
        if (value == null) return "";

        return "\"" + value.replace("\"", "\"\"") + "\"";
    }
}
