package in.aushadhisetu.reservation;

import in.aushadhisetu.storage.CsvFileStorage;
import in.aushadhisetu.common.ApiException;
import in.aushadhisetu.inventory.InventoryBatch;
import in.aushadhisetu.inventory.InventoryBatchRepository;
import in.aushadhisetu.inventory.InventoryService;
import in.aushadhisetu.medicine.Medicine;
import in.aushadhisetu.medicine.MedicineRepository;
import in.aushadhisetu.pharmacy.Pharmacy;
import in.aushadhisetu.pharmacy.PharmacyRepository;
import in.aushadhisetu.stock.MovementType;
import in.aushadhisetu.stock.StockMovement;
import in.aushadhisetu.stock.StockMovementRepository;
import in.aushadhisetu.user.AppUser;
import in.aushadhisetu.user.Role;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.List;

@Service
public class ReservationService {
    private final ReservationRepository reservations;
    private final InventoryBatchRepository batches;
    private final StockMovementRepository movements;
    private final InventoryService inventoryService;
    private final MedicineRepository medicines;
    private final PharmacyRepository pharmacies;
    public ReservationService(ReservationRepository reservations, InventoryBatchRepository batches,
                              StockMovementRepository movements, InventoryService inventoryService,
                              MedicineRepository medicines, PharmacyRepository pharmacies) {
        this.reservations = reservations; this.batches = batches; this.movements = movements;
        this.inventoryService = inventoryService; this.medicines = medicines; this.pharmacies = pharmacies;
    }
    public ReservationDtos.ReservationResponse create(AppUser patient, ReservationDtos.CreateRequest request) {
        synchronized (CsvFileStorage.FILE_LOCK) {
                if (patient.getRole() != Role.PATIENT) throw ApiException.forbidden("Only patient accounts can reserve stock");
                InventoryBatch batch = batches.findById(request.batchId()).orElseThrow(() -> ApiException.notFound("Medicine batch was not found"));
                if (batch.getExpiryDate().isBefore(LocalDate.now())) throw ApiException.conflict("This medicine batch has expired");
                Medicine medicine = medicines.findById(batch.getMedicineId()).orElseThrow(() -> ApiException.notFound("Medicine was not found"));
                Pharmacy pharmacy = pharmacies.findById(batch.getPharmacyId()).orElseThrow(() -> ApiException.notFound("Pharmacy was not found"));
                if (medicine.isPrescriptionRequired())
                    throw ApiException.forbidden("This demo does not reserve prescription-only medicines. Contact a licensed pharmacist and follow your prescriber's instructions.");
                if (batch.getQuantity() < request.quantity()) throw ApiException.conflict("Not enough stock is available. Refresh the results.");
                batch.setQuantity(batch.getQuantity() - request.quantity());
                batch = batches.save(batch); // CSV persistence stores each stock change immediately.
                Reservation reservation = reservations.save(new Reservation(patient, pharmacy, batch, medicine, request.quantity(), request.note()));
                movements.save(new StockMovement(pharmacy, medicine, batch, MovementType.RESERVED,
                        -request.quantity(), patient.getEmail(), "Reserved for " + patient.getName()));
                return toResponse(reservation);
    
        }
    }
    public List<ReservationDtos.ReservationResponse> mine(AppUser patient) {
        return reservations.findByPatientIdOrderByCreatedAtDesc(patient.getId()).stream().map(this::toResponse).toList();
    }
    public List<ReservationDtos.ReservationResponse> forPharmacy(AppUser user) {
        Pharmacy pharmacy = inventoryService.requirePharmacy(user);
        return reservations.findByPharmacyIdOrderByCreatedAtDesc(pharmacy.getId()).stream().map(this::toResponse).toList();
    }
    public ReservationDtos.ReservationResponse updateStatus(AppUser actor, String id, ReservationStatus next) {
        synchronized (CsvFileStorage.FILE_LOCK) {
                Reservation reservation = reservations.findById(id).orElseThrow(() -> ApiException.notFound("Reservation was not found"));
                Pharmacy pharmacy = pharmacies.findById(reservation.getPharmacyId()).orElseThrow(() -> ApiException.notFound("Pharmacy was not found"));
                boolean isOwner = pharmacy.getOwnerId().equals(actor.getId());
                boolean isPatient = reservation.getPatientId().equals(actor.getId());
                if (actor.getRole() == Role.ADMIN) { /* administrator may update cases */ }
                else if (actor.getRole() == Role.PHARMACY && isOwner) { /* allowed */ }
                else if (actor.getRole() == Role.PATIENT && isPatient && next == ReservationStatus.CANCELLED) { /* patient cancellation */ }
                else throw ApiException.forbidden("You do not have access to this reservation");

                ReservationStatus current = reservation.getStatus();
                if (current == ReservationStatus.FULFILLED || current == ReservationStatus.CANCELLED)
                    throw ApiException.conflict("This reservation is already closed");
                boolean allowed = (current == ReservationStatus.PENDING && (next == ReservationStatus.CONFIRMED || next == ReservationStatus.CANCELLED))
                        || (current == ReservationStatus.CONFIRMED && (next == ReservationStatus.READY_FOR_PICKUP || next == ReservationStatus.CANCELLED))
                        || (current == ReservationStatus.READY_FOR_PICKUP && next == ReservationStatus.FULFILLED);
                if (!allowed) throw ApiException.badRequest("That status transition is not allowed");

                if (next == ReservationStatus.CANCELLED) {
                    InventoryBatch batch = batches.findById(reservation.getBatchId()).orElseThrow(() -> ApiException.notFound("Inventory batch was not found"));
                    batch.setQuantity(batch.getQuantity() + reservation.getQuantity());
                    batch = batches.save(batch);
                    Medicine medicine = medicines.findById(batch.getMedicineId()).orElseThrow(() -> ApiException.notFound("Medicine was not found"));
                    movements.save(new StockMovement(pharmacy, medicine, batch, MovementType.RESERVATION_RELEASED,
                            reservation.getQuantity(), actor.getEmail(), "Reservation cancelled; stock returned"));
                } else if (next == ReservationStatus.FULFILLED) {
                    InventoryBatch batch = batches.findById(reservation.getBatchId()).orElseThrow(() -> ApiException.notFound("Inventory batch was not found"));
                    Medicine medicine = medicines.findById(batch.getMedicineId()).orElseThrow(() -> ApiException.notFound("Medicine was not found"));
                    movements.save(new StockMovement(pharmacy, medicine, batch, MovementType.DISPENSED, 0,
                            actor.getEmail(), "Reservation collected by patient"));
                }
                reservation.setStatus(next);
                return toResponse(reservations.save(reservation));
    
        }
    }

    private ReservationDtos.ReservationResponse toResponse(Reservation r) {
        return new ReservationDtos.ReservationResponse(r.getId(), r.getPatientName(), r.getPharmacyName(),
                r.getMedicineName(), r.getStrength(), r.getBatchNumber(), r.getQuantity(), r.getUnitPrice(),
                r.getStatus(), r.getCreatedAt(), r.getUpdatedAt(), r.getNote());
    }
}
