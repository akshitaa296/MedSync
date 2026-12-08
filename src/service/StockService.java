
package service;

import comparators.BatchExpiryComparator;
import dao.MedicineDAO;
import dao.BatchDAO;
import enums.MedicineType;
import exceptions.*;
import io.FileLogger;
import model.*;

import java.time.LocalDate;
import java.util.*;

public class StockService {

    private final MedicineDAO medicineDAO = new MedicineDAO();
    private final BatchDAO batchDAO = new BatchDAO();

    // ADD MEDICINE
    public Medicine addMedicine(MedicineType type, String name,
            double price, int minStock, boolean rx) {

        if (type == null || name == null || name.isBlank()
                || price < 0 || minStock < 0) {
            throw new IllegalArgumentException("Invalid medicine details.");
        }

        int id = medicineDAO.addMedicineAndGetId(
                name, price, minStock, type.name(), rx
        );

        if (id == -1) {
            throw new IllegalStateException("Could not save medicine to database.");
        }

        Medicine medicine;

        switch (type) {
            case TABLET:
                medicine = new Tablet(id, name, price, minStock, rx);
                break;
            case SYRUP:
                medicine = new Syrup(id, name, price, minStock, rx);
                break;
            default:
                medicine = new Injection(id, name, price, minStock, rx);
        }

        FileLogger.log("Medicine added: " + name + " (ID " + id + ")");
        return medicine;
    }

    // FIND MEDICINE
    public Medicine findById(int id) throws MedicineNotFoundException {

        Medicine medicine = medicineDAO.getMedicineById(id);

        if (medicine == null) {
            throw new MedicineNotFoundException(
                    "No medicine found with ID " + id
            );
        }

        return medicine;
    }

    // SEARCH MEDICINES
    public List<Medicine> searchByName(String text) {

        List<Medicine> result = new ArrayList<>();

        for (Medicine medicine : medicineDAO.getAllMedicines()) {
            if (medicine.getName().toLowerCase()
                    .contains(text.toLowerCase())) {
                result.add(medicine);
            }
        }

        Collections.sort(result);
        return result;
    }

    // GET ALL MEDICINES
    public List<Medicine> getAllMedicines() {

        List<Medicine> list = medicineDAO.getAllMedicines();
        Collections.sort(list);

        return list;
    }

    // DELETE MEDICINE
    public void deleteMedicine(int id) throws MedicineNotFoundException {

        Medicine medicine = findById(id);

        if (!medicineDAO.deleteMedicine(id)) {
            throw new IllegalStateException(
                    "Could not delete medicine. It may be referenced by other records."
            );
        }

        FileLogger.log("Medicine deleted: " + medicine.getName());
    }

    // ADD BATCH
    public void addBatch(int medId, String batchNo,
            LocalDate expiry, int qty)
            throws MedicineNotFoundException,
            ExpiredBatchException, InvalidInputException {

        findById(medId);

        if (qty <= 0) {
            throw new InvalidInputException(
                    "Quantity must be greater than 0."
            );
        }

        if (batchNo == null || batchNo.isBlank()) {
            throw new InvalidInputException(
                    "Batch number cannot be empty."
            );
        }

        if (expiry == null || expiry.isBefore(LocalDate.now())) {
            throw new ExpiredBatchException(
                    "Batch is expired or expiry date is invalid."
            );
        }

        for (Batch existing : batchDAO.getBatchesByMedicineId(medId)) {
            if (existing.getBatchNo().equalsIgnoreCase(batchNo)) {
                throw new InvalidInputException(
                        "This batch number already exists for this medicine."
                );
            }
        }

        Batch batch = new Batch(medId, batchNo, expiry, qty);

        if (!batchDAO.addBatch(batch)) {
            throw new IllegalStateException("Could not save batch to database.");
        }

        FileLogger.log("Batch added: " + batchNo
                + " for medicine ID " + medId + ", qty " + qty);
    }

    // GET BATCHES
    public Set<Batch> getBatches(int medId)
            throws MedicineNotFoundException {

        findById(medId);

        TreeSet<Batch> batches =
                new TreeSet<>(new BatchExpiryComparator());

        batches.addAll(batchDAO.getBatchesByMedicineId(medId));

        return Collections.unmodifiableSet(batches);
    }

    // GET SELLABLE STOCK
    public int getSellableStock(int medId)
            throws MedicineNotFoundException {

        int total = 0;

        for (Batch batch : getBatches(medId)) {
            if (!batch.isExpired()) {
                total += batch.getQuantity();
            }
        }

        return total;
    }

    // FEFO DISPENSING
    public List<String> dispense(int medId, int qty)
            throws OutOfStockException,
            MedicineNotFoundException, InvalidInputException {

        findById(medId);

        if (qty <= 0) {
            throw new InvalidInputException(
                    "Dispensing quantity must be greater than 0."
            );
        }

        int available = getSellableStock(medId);

        if (available < qty) {
            throw new OutOfStockException(
                    "Only " + available +
                    " units available, requested " + qty
            );
        }

        List<String> used = new ArrayList<>();
        int remaining = qty;

        for (Batch batch : getBatches(medId)) {

            if (remaining == 0) break;

            if (batch.isExpired() || batch.getQuantity() <= 0) {
                continue;
            }

            int take = Math.min(batch.getQuantity(), remaining);
            int newQuantity = batch.getQuantity() - take;

            // Update actual MySQL batch quantity
            boolean updated = batchDAO.updateBatchQuantity(
                    batch.getBatchId(), newQuantity
            );

            if (!updated) {
                throw new IllegalStateException(
                        "Database stock update failed for batch "
                                + batch.getBatchNo()
                );
            }

            remaining -= take;

            used.add(take + " from Batch " + batch.getBatchNo()
                    + " (exp " + batch.getExpiryDate() + ")");
        }

        FileLogger.log("Dispensed " + qty
                + " units of medicine ID " + medId);

        return used;
    }

    // LOW STOCK REPORT
    public List<Medicine> getLowStockMedicines()
            throws MedicineNotFoundException {

        List<Medicine> low = new ArrayList<>();

        for (Medicine medicine : getAllMedicines()) {
            if (getSellableStock(medicine.getId())
                    < medicine.getMinStock()) {
                low.add(medicine);
            }
        }

        return low;
    }

    // EXPIRING BATCH REPORT
    public List<String> getExpiringBatchLines(int days) {

        List<String> lines = new ArrayList<>();

        for (Medicine medicine : getAllMedicines()) {

            for (Batch batch :
                    batchDAO.getBatchesByMedicineId(medicine.getId())) {

                if (batch.isExpiringSoon(days)
                        && batch.getQuantity() > 0) {

                    lines.add(medicine.getName() + " -> " + batch);
                }
            }
        }

        return lines;
    }

    // EXPIRED BATCH REPORT
    public List<String> getExpiredBatchLines() {

        List<String> lines = new ArrayList<>();

        for (Medicine medicine : getAllMedicines()) {

            for (Batch batch :
                    batchDAO.getBatchesByMedicineId(medicine.getId())) {

                if (batch.isExpired()) {
                    lines.add(medicine.getName() + " -> " + batch);
                }
            }
        }

        return lines;
    }
}
