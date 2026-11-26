package in.aushadhisetu.inventory;

import in.aushadhisetu.storage.CsvCrudRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface InventoryBatchRepository extends CsvCrudRepository<InventoryBatch> {
    List<InventoryBatch> findByQuantityGreaterThanAndExpiryDateAfterOrderByUpdatedAtDesc(Integer quantity, LocalDate today);
    List<InventoryBatch> findByPharmacyIdOrderByUpdatedAtDesc(String pharmacyId);
    Optional<InventoryBatch> findByIdAndPharmacyId(String id, String pharmacyId);
    long countByQuantityLessThanEqualAndPharmacyId(Integer threshold, String pharmacyId);
    long countByExpiryDateBetweenAndPharmacyId(LocalDate from, LocalDate to, String pharmacyId);
    long countByQuantityLessThanEqual(Integer threshold);
    long countByExpiryDateBetween(LocalDate from, LocalDate to);
}
