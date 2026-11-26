package in.aushadhisetu.medicine;

import in.aushadhisetu.storage.CsvCrudRepository;
import java.util.List;

public interface MedicineRepository extends CsvCrudRepository<Medicine> {
    List<Medicine> findTop30ByNameContainingIgnoreCaseOrBrandContainingIgnoreCaseOrderByNameAsc(String name, String brand);
}
