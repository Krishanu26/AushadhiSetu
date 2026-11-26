package in.aushadhisetu.pharmacy;

import in.aushadhisetu.common.ApiException;
import in.aushadhisetu.storage.AbstractCsvRepository;
import in.aushadhisetu.storage.CsvFileStorage;
import org.springframework.stereotype.Repository;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Repository
public class CsvPharmacyRepository extends AbstractCsvRepository<Pharmacy> implements PharmacyRepository {
    public CsvPharmacyRepository(CsvFileStorage storage) { super(storage, Pharmacy.class, "pharmacies.csv"); }
    @Override public Pharmacy save(Pharmacy pharmacy) {
        Optional<Pharmacy> duplicate = findByOwnerId(pharmacy.getOwnerId());
        if (duplicate.isPresent() && !duplicate.get().getId().equals(pharmacy.getId())) throw ApiException.conflict("This account already has a pharmacy profile");
        return super.save(pharmacy);
    }
    @Override public Optional<Pharmacy> findByOwnerId(String ownerId) { return findAll().stream().filter(p -> p.getOwnerId().equals(ownerId)).findFirst(); }
    @Override public List<Pharmacy> findByVerifiedTrueOrderByNameAsc() { return findAll().stream().filter(Pharmacy::isVerified).sorted(Comparator.comparing(Pharmacy::getName, String.CASE_INSENSITIVE_ORDER)).toList(); }
    @Override public long countByVerifiedTrue() { return findAll().stream().filter(Pharmacy::isVerified).count(); }
}
