package in.aushadhisetu.reservation;

import in.aushadhisetu.storage.AbstractCsvRepository;
import in.aushadhisetu.storage.CsvFileStorage;
import org.springframework.stereotype.Repository;
import java.util.Comparator;
import java.util.List;

@Repository
public class CsvReservationRepository extends AbstractCsvRepository<Reservation> implements ReservationRepository {
    public CsvReservationRepository(CsvFileStorage storage) { super(storage, Reservation.class, "reservations.csv"); }
    @Override public List<Reservation> findByPatientIdOrderByCreatedAtDesc(String patientId) { return findAll().stream().filter(r -> r.getPatientId().equals(patientId)).sorted(Comparator.comparing(Reservation::getCreatedAt).reversed()).toList(); }
    @Override public List<Reservation> findByPharmacyIdOrderByCreatedAtDesc(String pharmacyId) { return findAll().stream().filter(r -> r.getPharmacyId().equals(pharmacyId)).sorted(Comparator.comparing(Reservation::getCreatedAt).reversed()).toList(); }
    @Override public long countByPatientId(String patientId) { return findAll().stream().filter(r -> r.getPatientId().equals(patientId)).count(); }
    @Override public long countByPatientIdAndStatusIn(String patientId, List<ReservationStatus> statuses) { return findAll().stream().filter(r -> r.getPatientId().equals(patientId) && statuses.contains(r.getStatus())).count(); }
    @Override public long countByPharmacyIdAndStatusIn(String pharmacyId, List<ReservationStatus> statuses) { return findAll().stream().filter(r -> r.getPharmacyId().equals(pharmacyId) && statuses.contains(r.getStatus())).count(); }
    @Override public long countByStatus(ReservationStatus status) { return findAll().stream().filter(r -> r.getStatus() == status).count(); }
}
