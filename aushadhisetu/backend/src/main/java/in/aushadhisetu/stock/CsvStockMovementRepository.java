package in.aushadhisetu.stock;

import in.aushadhisetu.storage.AbstractCsvRepository;
import in.aushadhisetu.storage.CsvFileStorage;
import org.springframework.stereotype.Repository;
import java.util.Comparator;
import java.util.List;

@Repository
public class CsvStockMovementRepository extends AbstractCsvRepository<StockMovement> implements StockMovementRepository {
    public CsvStockMovementRepository(CsvFileStorage storage) { super(storage, StockMovement.class, "stock_movements.csv"); }
    @Override public List<StockMovement> findTop12ByPharmacyIdOrderByCreatedAtDesc(String pharmacyId) { return findAll().stream().filter(m -> m.getPharmacyId().equals(pharmacyId)).sorted(Comparator.comparing(StockMovement::getCreatedAt).reversed()).limit(12).toList(); }
    @Override public List<StockMovement> findTop12ByOrderByCreatedAtDesc() { return findAll().stream().sorted(Comparator.comparing(StockMovement::getCreatedAt).reversed()).limit(12).toList(); }
}
