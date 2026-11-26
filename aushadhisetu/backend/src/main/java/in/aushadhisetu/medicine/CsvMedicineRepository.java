package in.aushadhisetu.medicine;

import in.aushadhisetu.storage.AbstractCsvRepository;
import in.aushadhisetu.storage.CsvFileStorage;
import org.springframework.stereotype.Repository;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

@Repository
public class CsvMedicineRepository extends AbstractCsvRepository<Medicine> implements MedicineRepository {
    public CsvMedicineRepository(CsvFileStorage storage) { super(storage, Medicine.class, "medicines.csv"); }
    @Override public List<Medicine> findTop30ByNameContainingIgnoreCaseOrBrandContainingIgnoreCaseOrderByNameAsc(String name, String brand) {
        String n = name == null ? "" : name.toLowerCase(Locale.ROOT);
        String b = brand == null ? "" : brand.toLowerCase(Locale.ROOT);
        return findAll().stream().filter(m -> m.getName().toLowerCase(Locale.ROOT).contains(n) || m.getBrand().toLowerCase(Locale.ROOT).contains(b))
                .sorted(Comparator.comparing(Medicine::getName, String.CASE_INSENSITIVE_ORDER)).limit(30).toList();
    }
}
