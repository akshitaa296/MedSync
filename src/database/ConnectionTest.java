
package database;

import java.sql.Connection;
import java.sql.SQLException;

public class ConnectionTest {

    public static void main(String[] args) {

        Connection con = DatabaseConnection.getConnection();

        if (con != null) {
            System.out.println("MedSync is connected to MySQL!");

            try {
                con.close();
                System.out.println("Connection closed successfully.");

            } catch (SQLException e) {
                e.printStackTrace();
            }
        } else {
            System.out.println("Unable to connect to database.");
        }
    }
}
