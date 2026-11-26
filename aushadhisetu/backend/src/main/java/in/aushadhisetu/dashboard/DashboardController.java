package in.aushadhisetu.dashboard;

import in.aushadhisetu.common.ApiException;
import in.aushadhisetu.common.CurrentUserService;
import in.aushadhisetu.inventory.InventoryBatchRepository;
import in.aushadhisetu.pharmacy.Pharmacy;
import in.aushadhisetu.pharmacy.PharmacyRepository;
import in.aushadhisetu.reservation.ReservationRepository;
import in.aushadhisetu.reservation.ReservationStatus;
import in.aushadhisetu.stock.StockMovement;
import in.aushadhisetu.stock.StockMovementRepository;
import in.aushadhisetu.user.AppUser;
import in.aushadhisetu.user.AppUserRepository;
import in.aushadhisetu.user.Role;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {
    private final CurrentUserService currentUser;
    private final InventoryBatchRepository batches;
    private final ReservationRepository reservations;
    private final PharmacyRepository pharmacies;
    private final AppUserRepository users;
    private final StockMovementRepository movements;
    public DashboardController(CurrentUserService currentUser, InventoryBatchRepository batches,
                               ReservationRepository reservations, PharmacyRepository pharmacies,
                               AppUserRepository users, StockMovementRepository movements) {
        this.currentUser = currentUser; this.batches = batches; this.reservations = reservations;
        this.pharmacies = pharmacies; this.users = users; this.movements = movements;
    }

    @GetMapping("/summary")
    public Summary summary(Authentication auth) {
        AppUser user = currentUser.require(auth);
        LocalDate today = LocalDate.now(); LocalDate inNinetyDays = today.plusDays(90);
        if (user.getRole() == Role.PATIENT) {
            return new Summary("PATIENT", reservations.countByPatientId(user.getId()),
                    reservations.countByPatientIdAndStatusIn(user.getId(), List.of(ReservationStatus.PENDING, ReservationStatus.CONFIRMED, ReservationStatus.READY_FOR_PICKUP)),
                    reservations.countByPatientIdAndStatusIn(user.getId(), List.of(ReservationStatus.FULFILLED)), 0, 0, 0, 0, 0);
        }
        if (user.getRole() == Role.PHARMACY) {
            Pharmacy pharmacy = pharmacies.findByOwnerId(user.getId()).orElseThrow(() -> ApiException.notFound("Pharmacy profile is missing"));
            List<in.aushadhisetu.inventory.InventoryBatch> pharmacyBatches = batches.findByPharmacyIdOrderByUpdatedAtDesc(pharmacy.getId());
            long stockUnits = pharmacyBatches.stream().mapToLong(b -> b.getQuantity()).sum();
            return new Summary("PHARMACY", pharmacyBatches.size(),
                    reservations.countByPharmacyIdAndStatusIn(pharmacy.getId(), List.of(ReservationStatus.PENDING)),
                    reservations.countByPharmacyIdAndStatusIn(pharmacy.getId(), List.of(ReservationStatus.READY_FOR_PICKUP)),
                    stockUnits, pharmacyBatches.stream().filter(b -> b.getQuantity() <= 10).count(),
                    pharmacyBatches.stream().filter(b -> !b.getExpiryDate().isBefore(today) && !b.getExpiryDate().isAfter(inNinetyDays)).count(), 0, 0);
        }
        List<in.aushadhisetu.inventory.InventoryBatch> allBatches = batches.findAll();
        long stockUnits = allBatches.stream().mapToLong(b -> b.getQuantity()).sum();
        return new Summary("ADMIN", allBatches.size(), reservations.countByStatus(ReservationStatus.PENDING),
                reservations.countByStatus(ReservationStatus.FULFILLED), stockUnits,
                allBatches.stream().filter(b -> b.getQuantity() <= 10).count(),
                allBatches.stream().filter(b -> !b.getExpiryDate().isBefore(today) && !b.getExpiryDate().isAfter(inNinetyDays)).count(),
                pharmacies.countByVerifiedTrue(), users.countByRole(Role.PATIENT));
    }

    @GetMapping("/activity")
    public List<Activity> activity(Authentication auth) {
        AppUser user = currentUser.require(auth);
        if (user.getRole() == Role.PATIENT) return List.of();
        List<StockMovement> list;
        if (user.getRole() == Role.PHARMACY) {
            Pharmacy pharmacy = pharmacies.findByOwnerId(user.getId()).orElseThrow(() -> ApiException.notFound("Pharmacy profile is missing"));
            list = movements.findTop12ByPharmacyIdOrderByCreatedAtDesc(pharmacy.getId());
        } else list = movements.findTop12ByOrderByCreatedAtDesc();
        return list.stream().map(m -> new Activity(m.getId(), m.getMedicineName(), m.getPharmacyName(),
                m.getType(), m.getQuantityDelta(), m.getActorEmail(), m.getNote(), m.getCreatedAt())).toList();
    }

    public record Summary(String role, long primaryCount, long secondaryCount, long tertiaryCount,
                          long stockUnits, long lowStockBatches, long expiringBatches,
                          long activePharmacies, long registeredPatients) {}
    public record Activity(String id, String medicineName, String pharmacyName, String type,
                           Integer quantityDelta, String actor, String note, java.time.LocalDateTime createdAt) {}
}
