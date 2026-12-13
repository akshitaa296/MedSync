
package dao;

import database.DatabaseConnection;
import model.Batch;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BatchDAO {

    // ADD BATCH
    public boolean addBatch(Batch batch) {

        String sql = "INSERT INTO batches "
                + "(medicine_id, batch_no, expiry_date, quantity) "
                + "VALUES (?, ?, ?, ?)";

        try (Connection con = DatabaseConnection.getConnection()) {

            if (con == null) return false;

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, batch.getMedId());
                ps.setString(2, batch.getBatchNo());
                ps.setDate(3, Date.valueOf(batch.getExpiryDate()));
                ps.setInt(4, batch.getQuantity());

                return ps.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            System.out.println("Add batch error: " + e.getMessage());
            return false;
        }
    }

    // GET BATCH BY ID
    public Batch getBatchById(int id) {

        String sql = "SELECT * FROM batches WHERE batch_id = ?";

        try (Connection con = DatabaseConnection.getConnection()) {

            if (con == null) return null;

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, id);

                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) return createBatch(rs);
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

        String sql = "SELECT * FROM batches "
                + "ORDER BY expiry_date, batch_id";

        try (Connection con = DatabaseConnection.getConnection()) {

            if (con == null) return batches;

            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    batches.add(createBatch(rs));
                }
            }

        } catch (SQLException e) {
            System.out.println("Fetch batches error: " + e.getMessage());
        }

        return batches;
    }

    // GET BATCHES BY MEDICINE ID
    public List<Batch> getBatchesByMedicineId(int medicineId) {

        List<Batch> batches = new ArrayList<>();

        String sql = "SELECT * FROM batches "
                + "WHERE medicine_id = ? "
                + "ORDER BY expiry_date, batch_id";

        try (Connection con = DatabaseConnection.getConnection()) {

            if (con == null) return batches;

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, medicineId);

                try (ResultSet rs = ps.executeQuery()) {

                    while (rs.next()) {
                        batches.add(createBatch(rs));
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println("Fetch medicine batches error: "
                    + e.getMessage());
        }

        return batches;
    }

    // UPDATE BATCH QUANTITY
    public boolean updateBatchQuantity(int batchId, int quantity) {

        if (quantity < 0) return false;

        String sql = "UPDATE batches SET quantity = ? WHERE batch_id = ?";

        try (Connection con = DatabaseConnection.getConnection()) {

            if (con == null) return false;

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, quantity);
                ps.setInt(2, batchId);

                return ps.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            System.out.println("Update batch error: " + e.getMessage());
            return false;
        }
    }

    // DELETE BATCH
    public boolean deleteBatch(int batchId) {

        String sql = "DELETE FROM batches WHERE batch_id = ?";

        try (Connection con = DatabaseConnection.getConnection()) {

            if (con == null) return false;

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, batchId);

                return ps.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            System.out.println("Delete batch error: " + e.getMessage());
            return false;
        }
    }

    /*
     * TRANSACTIONAL FEFO DISPENSING
     *
     * All batch deductions happen in one transaction.
     * If any update fails, every deduction is rolled back.
     *
     * Returns:
     * - List of used batches on success
     * - Empty list if stock is insufficient
     * - Throws SQLException if a database operation fails
     */
    public List<String> dispenseFEFO(int medicineId, int requestedQty)
            throws SQLException {

        if (requestedQty <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be greater than zero."
            );
        }

        String selectSQL =
                "SELECT batch_id, batch_no, expiry_date, quantity "
              + "FROM batches "
              + "WHERE medicine_id = ? "
              + "AND expiry_date >= CURDATE() "
              + "AND quantity > 0 "
              + "ORDER BY expiry_date, batch_id "
              + "FOR UPDATE";

        String updateSQL =
                "UPDATE batches "
              + "SET quantity = quantity - ? "
              + "WHERE batch_id = ? AND quantity >= ?";

        Connection con = DatabaseConnection.getConnection();

        if (con == null) {
            throw new SQLException("Database connection unavailable.");
        }

        try (con) {

            con.setAutoCommit(false);

            try {

                List<Batch> availableBatches = new ArrayList<>();
                int totalAvailable = 0;

                // Lock eligible batches in FEFO order.
                try (PreparedStatement ps =
                             con.prepareStatement(selectSQL)) {

                    ps.setInt(1, medicineId);

                    try (ResultSet rs = ps.executeQuery()) {

                        while (rs.next()) {

                            Batch batch = new Batch(
                                    rs.getInt("batch_id"),
                                    medicineId,
                                    rs.getString("batch_no"),
                                    rs.getDate("expiry_date").toLocalDate(),
                                    rs.getInt("quantity")
                            );

                            availableBatches.add(batch);
                            totalAvailable += batch.getQuantity();
                        }
                    }
                }

                // Do not change any stock if insufficient.
                if (totalAvailable < requestedQty) {
                    con.rollback();
                    return new ArrayList<>();
                }

                List<String> used = new ArrayList<>();
                int remaining = requestedQty;

                try (PreparedStatement ps =
                             con.prepareStatement(updateSQL)) {

                    for (Batch batch : availableBatches) {

                        if (remaining == 0) break;

                        int take = Math.min(
                                batch.getQuantity(),
                                remaining
                        );

                        ps.setInt(1, take);
                        ps.setInt(2, batch.getBatchId());
                        ps.setInt(3, take);

                        int updated = ps.executeUpdate();

                        if (updated != 1) {
                            throw new SQLException(
                                    "Stock update failed for batch "
                                            + batch.getBatchNo()
                            );
                        }

                        remaining -= take;

                        used.add(
                                take + " from Batch "
                                + batch.getBatchNo()
                                + " (exp "
                                + batch.getExpiryDate()
                                + ")"
                        );
                    }
                }

                if (remaining != 0) {
                    throw new SQLException(
                            "Unable to deduct the complete quantity."
                    );
                }

                // Save all deductions together.
                con.commit();

                return used;

            } catch (SQLException | RuntimeException e) {

                try {
                    con.rollback();
                } catch (SQLException rollbackError) {
                    e.addSuppressed(rollbackError);
                }

                throw e;
            }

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
