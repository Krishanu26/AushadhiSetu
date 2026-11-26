package in.aushadhisetu.reservation;

import in.aushadhisetu.storage.CsvCrudRepository;
import java.util.List;

public interface ReservationRepository extends CsvCrudRepository<Reservation> {
    List<Reservation> findByPatientIdOrderByCreatedAtDesc(String patientId);
    List<Reservation> findByPharmacyIdOrderByCreatedAtDesc(String pharmacyId);
    long countByPatientId(String patientId);
    long countByPatientIdAndStatusIn(String patientId, List<ReservationStatus> statuses);
    long countByPharmacyIdAndStatusIn(String pharmacyId, List<ReservationStatus> statuses);
    long countByStatus(ReservationStatus status);
}
