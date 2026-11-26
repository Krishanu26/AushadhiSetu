package in.aushadhisetu.inventory;

import in.aushadhisetu.common.ApiException;
import in.aushadhisetu.storage.AbstractCsvRepository;
import in.aushadhisetu.storage.CsvFileStorage;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Repository
public class CsvInventoryBatchRepository extends AbstractCsvRepository<InventoryBatch> implements InventoryBatchRepository {
    public CsvInventoryBatchRepository(CsvFileStorage storage) { super(storage, InventoryBatch.class, "inventory_batches.csv"); }
    @Override public InventoryBatch save(InventoryBatch batch) {
        boolean duplicate = findAll().stream().anyMatch(b -> b.getPharmacyId().equals(batch.getPharmacyId()) && b.getBatchNumber().equalsIgnoreCase(batch.getBatchNumber()) && !b.getId().equals(batch.getId()));
        if (duplicate) throw ApiException.conflict("This batch number already exists in your pharmacy");
        return super.save(batch);
    }
    @Override public List<InventoryBatch> findByQuantityGreaterThanAndExpiryDateAfterOrderByUpdatedAtDesc(Integer quantity, LocalDate today) {
        return findAll().stream().filter(b -> b.getQuantity() > quantity && b.getExpiryDate().isAfter(today)).sorted(Comparator.comparing(InventoryBatch::getUpdatedAt).reversed()).toList();
    }
    @Override public List<InventoryBatch> findByPharmacyIdOrderByUpdatedAtDesc(String pharmacyId) {
        return findAll().stream().filter(b -> b.getPharmacyId().equals(pharmacyId)).sorted(Comparator.comparing(InventoryBatch::getUpdatedAt).reversed()).toList();
    }
    @Override public Optional<InventoryBatch> findByIdAndPharmacyId(String id, String pharmacyId) { return findById(id).filter(b -> b.getPharmacyId().equals(pharmacyId)); }
    @Override public long countByQuantityLessThanEqualAndPharmacyId(Integer threshold, String pharmacyId) { return findAll().stream().filter(b -> b.getPharmacyId().equals(pharmacyId) && b.getQuantity() <= threshold).count(); }
    @Override public long countByExpiryDateBetweenAndPharmacyId(LocalDate from, LocalDate to, String pharmacyId) { return findAll().stream().filter(b -> b.getPharmacyId().equals(pharmacyId) && !b.getExpiryDate().isBefore(from) && !b.getExpiryDate().isAfter(to)).count(); }
    @Override public long countByQuantityLessThanEqual(Integer threshold) { return findAll().stream().filter(b -> b.getQuantity() <= threshold).count(); }
    @Override public long countByExpiryDateBetween(LocalDate from, LocalDate to) { return findAll().stream().filter(b -> !b.getExpiryDate().isBefore(from) && !b.getExpiryDate().isAfter(to)).count(); }
}
