
package dao;

import database.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DispenseDAO {

    public static class DispenseLine {
        private final int medicineId;
        private final int quantity;
        private final double unitPrice;
        private final boolean requiresPrescription;
        private final Integer patientId;
        private final Integer prescriptionId;

        public DispenseLine(
                int medicineId,
                int quantity,
                double unitPrice,
                boolean requiresPrescription,
                Integer patientId,
                Integer prescriptionId) {

            this.medicineId = medicineId;
            this.quantity = quantity;
            this.unitPrice = unitPrice;
            this.requiresPrescription = requiresPrescription;
            this.patientId = patientId;
            this.prescriptionId = prescriptionId;
        }
    }

    public static class SaleResult {
        public final int saleId;
        public final double subtotal;
        public final double gst;
        public final double total;
        public final List<String> batchDetails;

        public SaleResult(
                int saleId,
                double subtotal,
                double gst,
                double total,
                List<String> batchDetails) {

            this.saleId = saleId;
            this.subtotal = subtotal;
            this.gst = gst;
            this.total = total;
            this.batchDetails = batchDetails;
        }
    }

    public SaleResult completeSale(
            Integer patientId,
            List<DispenseLine> items,
            double gstRate) throws SQLException {

        if (items == null || items.isEmpty()) {
            throw new SQLException("Cart is empty.");
        }

        Connection con = DatabaseConnection.getConnection();

        if (con == null) {
            throw new SQLException("Database connection failed.");
        }

        try (con) {
            con.setAutoCommit(false);

            try {
                double subtotal = 0;
                List<String> batchDetails = new ArrayList<>();

                for (DispenseLine item : items) {

                    if (item.medicineId <= 0 || item.quantity <= 0
                            || item.unitPrice < 0) {
                        throw new SQLException("Invalid sale item.");
                    }

                    if (item.requiresPrescription) {
                        validateAndUpdatePrescription(con, item);
                    }

                    dispenseFEFO(con, item.medicineId,
                            item.quantity, batchDetails);

                    subtotal += item.quantity * item.unitPrice;
                }

                subtotal = round(subtotal);
                double gst = round(subtotal * gstRate);
                double total = round(subtotal + gst);

                int saleId = insertSale(
                        con, patientId, subtotal, gst, total);

                insertSaleItems(con, saleId, items);

                con.commit();

                return new SaleResult(
                        saleId, subtotal, gst, total, batchDetails);

            } catch (Exception e) {
                try {
                    con.rollback();
                } catch (SQLException rollbackError) {
                    e.addSuppressed(rollbackError);
                }

                if (e instanceof SQLException) {
                    throw (SQLException) e;
                }

                throw new SQLException(
                        "Checkout failed: " + e.getMessage(), e);
            }
        }
    }

    private void validateAndUpdatePrescription(
            Connection con, DispenseLine item) throws SQLException {

        if (item.patientId == null || item.prescriptionId == null) {
            throw new SQLException(
                    "Patient and prescription are required.");
        }

        String sql =
                "SELECT pi.prescription_item_id, " +
                "pi.prescribed_quantity, pi.dispensed_quantity " +
                "FROM prescriptions p " +
                "JOIN prescription_items pi " +
                "ON p.prescription_id = pi.prescription_id " +
                "WHERE p.prescription_id = ? " +
                "AND p.patient_id = ? " +
                "AND pi.medicine_id = ? " +
                "AND p.status = 'ACTIVE' " +
                "AND p.expiry_date >= CURDATE() " +
                "FOR UPDATE";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, item.prescriptionId);
            ps.setInt(2, item.patientId);
            ps.setInt(3, item.medicineId);

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) {
                    throw new SQLException(
                            "Invalid, expired or inactive prescription.");
                }

                int prescriptionItemId =
                        rs.getInt("prescription_item_id");

                int prescribed =
                        rs.getInt("prescribed_quantity");

                int dispensed =
                        rs.getInt("dispensed_quantity");

                if (item.quantity > prescribed - dispensed) {
                    throw new SQLException(
                            "Requested quantity exceeds prescription balance.");
                }

                String update =
                        "UPDATE prescription_items " +
                        "SET dispensed_quantity = dispensed_quantity + ? " +
                        "WHERE prescription_item_id = ?";

                try (PreparedStatement ups =
                             con.prepareStatement(update)) {

                    ups.setInt(1, item.quantity);
                    ups.setInt(2, prescriptionItemId);
                    ups.executeUpdate();
                }
            }
        }
    }

    private void dispenseFEFO(
            Connection con,
            int medicineId,
            int requestedQuantity,
            List<String> batchDetails) throws SQLException {

        String select =
                "SELECT batch_id, batch_no, expiry_date, quantity " +
                "FROM batches " +
                "WHERE medicine_id = ? " +
                "AND expiry_date >= CURDATE() " +
                "AND quantity > 0 " +
                "ORDER BY expiry_date ASC, batch_id ASC " +
                "FOR UPDATE";

        int remaining = requestedQuantity;

        try (PreparedStatement ps = con.prepareStatement(select)) {
            ps.setInt(1, medicineId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next() && remaining > 0) {

                    int batchId = rs.getInt("batch_id");
                    String batchNo = rs.getString("batch_no");
                    int available = rs.getInt("quantity");

                    int take = Math.min(available, remaining);

                    String update =
                            "UPDATE batches " +
                            "SET quantity = quantity - ? " +
                            "WHERE batch_id = ? AND quantity >= ?";

                    try (PreparedStatement ups =
                                 con.prepareStatement(update)) {

                        ups.setInt(1, take);
                        ups.setInt(2, batchId);
                        ups.setInt(3, take);

                        if (ups.executeUpdate() != 1) {
                            throw new SQLException(
                                    "Could not update batch " + batchNo);
                        }
                    }

                    batchDetails.add(
                            "Batch " + batchNo + ": " + take + " units");

                    remaining -= take;
                }
            }
        }

        if (remaining > 0) {
            throw new SQLException(
                    "Insufficient unexpired stock for medicine ID "
                            + medicineId);
        }
    }

    private int insertSale(
            Connection con,
            Integer patientId,
            double subtotal,
            double gst,
            double total) throws SQLException {

        String sql =
                "INSERT INTO sales " +
                "(patient_id, subtotal, gst, total_amount) " +
                "VALUES (?, ?, ?, ?)";

        try (PreparedStatement ps = con.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {

            if (patientId == null) {
                ps.setNull(1, Types.INTEGER);
            } else {
                ps.setInt(1, patientId);
            }

            ps.setDouble(2, subtotal);
            ps.setDouble(3, gst);
            ps.setDouble(4, total);

            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }

        throw new SQLException("Could not create sale record.");
    }

    private void insertSaleItems(
            Connection con,
            int saleId,
            List<DispenseLine> items) throws SQLException {

        String sql =
                "INSERT INTO sale_items " +
                "(sale_id, medicine_id, quantity, unit_price, amount) " +
                "VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            for (DispenseLine item : items) {
                ps.setInt(1, saleId);
                ps.setInt(2, item.medicineId);
                ps.setInt(3, item.quantity);
                ps.setDouble(4, item.unitPrice);
                ps.setDouble(5,
                        round(item.quantity * item.unitPrice));

                ps.addBatch();
            }

            ps.executeBatch();
        }
    }

    private double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
