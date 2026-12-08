
package dao;

import database.DatabaseConnection;
import model.Batch;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BatchDAO {

    // ADD BATCH
    public boolean addBatch(Batch batch) {

        String sql = "INSERT INTO batches " +
                "(medicine_id, batch_no, expiry_date, quantity) " +
                "VALUES (?, ?, ?, ?)";

        Connection con = DatabaseConnection.getConnection();
        if (con == null) return false;

        try (con;
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, batch.getMedId());
            ps.setString(2, batch.getBatchNo());
            ps.setDate(3, Date.valueOf(batch.getExpiryDate()));
            ps.setInt(4, batch.getQuantity());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Add batch error: " + e.getMessage());
            return false;
        }
    }

    // GET BATCH BY ID
    public Batch getBatchById(int id) {

        String sql = "SELECT * FROM batches WHERE batch_id = ?";

        Connection con = DatabaseConnection.getConnection();
        if (con == null) return null;

        try (con;
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return createBatch(rs);
                }
            }

        } catch (SQLException e) {
            System.out.println("Find batch error: " + e.getMessage());
        }

        return null;
    }

    // GET ALL BATCHES
    public List<Batch> getAllBatches() {

        List<Batch> batches = new ArrayList<>();

        String sql = "SELECT * FROM batches ORDER BY expiry_date";

        Connection con = DatabaseConnection.getConnection();
        if (con == null) return batches;

        try (con;
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                batches.add(createBatch(rs));
            }

        } catch (SQLException e) {
            System.out.println("Fetch batches error: " + e.getMessage());
        }

        return batches;
    }

    // GET BATCHES BY MEDICINE ID
    public List<Batch> getBatchesByMedicineId(int medicineId) {

        List<Batch> batches = new ArrayList<>();

        String sql = "SELECT * FROM batches " +
                "WHERE medicine_id = ? ORDER BY expiry_date";

        Connection con = DatabaseConnection.getConnection();
        if (con == null) return batches;

        try (con;
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, medicineId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    batches.add(createBatch(rs));
                }
            }

        } catch (SQLException e) {
            System.out.println("Fetch medicine batches error: " + e.getMessage());
        }

        return batches;
    }

    // UPDATE BATCH QUANTITY
    public boolean updateBatchQuantity(int batchId, int quantity) {

        if (quantity < 0) return false;

        String sql = "UPDATE batches SET quantity = ? WHERE batch_id = ?";

        Connection con = DatabaseConnection.getConnection();
        if (con == null) return false;

        try (con;
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, quantity);
            ps.setInt(2, batchId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Update batch error: " + e.getMessage());
            return false;
        }
    }

    // DELETE BATCH
    public boolean deleteBatch(int batchId) {

        String sql = "DELETE FROM batches WHERE batch_id = ?";

        Connection con = DatabaseConnection.getConnection();
        if (con == null) return false;

        try (con;
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, batchId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Delete batch error: " + e.getMessage());
            return false;
        }
    }

    // CONVERT DATABASE ROW INTO BATCH OBJECT
    private Batch createBatch(ResultSet rs) throws SQLException {

        return new Batch(
                rs.getInt("batch_id"),
                rs.getInt("medicine_id"),
                rs.getString("batch_no"),
                rs.getDate("expiry_date").toLocalDate(),
                rs.getInt("quantity")
        );
    }
}
