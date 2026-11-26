package in.aushadhisetu.stock;

import in.aushadhisetu.storage.CsvCrudRepository;
import java.util.List;

public interface StockMovementRepository extends CsvCrudRepository<StockMovement> {
    List<StockMovement> findTop12ByPharmacyIdOrderByCreatedAtDesc(String pharmacyId);
    List<StockMovement> findTop12ByOrderByCreatedAtDesc();
}
