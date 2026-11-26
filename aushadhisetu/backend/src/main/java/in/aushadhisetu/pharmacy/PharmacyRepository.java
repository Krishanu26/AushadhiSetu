package in.aushadhisetu.pharmacy;

import in.aushadhisetu.storage.CsvCrudRepository;
import java.util.List;
import java.util.Optional;

public interface PharmacyRepository extends CsvCrudRepository<Pharmacy> {
    Optional<Pharmacy> findByOwnerId(String ownerId);
    List<Pharmacy> findByVerifiedTrueOrderByNameAsc();
    long countByVerifiedTrue();
}
