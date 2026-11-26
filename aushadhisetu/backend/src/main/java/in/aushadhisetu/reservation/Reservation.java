package in.aushadhisetu.reservation;

import in.aushadhisetu.inventory.InventoryBatch;
import in.aushadhisetu.medicine.Medicine;
import in.aushadhisetu.pharmacy.Pharmacy;
import in.aushadhisetu.user.AppUser;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Reservation keeps a small immutable display snapshot so old requests remain readable if catalogue names change. */
public class Reservation {
    private String id;
    private String patientId;
    private String pharmacyId;
    private String batchId;
    private String patientName;
    private String pharmacyName;
    private String medicineName;
    private String strength;
    private String batchNumber;
    private BigDecimal unitPrice;
    private Integer quantity;
    private ReservationStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String note;

    protected Reservation() {}
    public Reservation(AppUser patient, Pharmacy pharmacy, InventoryBatch batch, Medicine medicine, Integer quantity, String note) {
        this.id = java.util.UUID.randomUUID().toString();
        this.patientId = patient.getId(); this.pharmacyId = pharmacy.getId(); this.batchId = batch.getId();
        this.patientName = patient.getName(); this.pharmacyName = pharmacy.getName();
        this.medicineName = medicine.getName(); this.strength = medicine.getStrength();
        this.batchNumber = batch.getBatchNumber(); this.unitPrice = batch.getMrp();
        this.quantity = quantity; this.status = ReservationStatus.PENDING; this.note = note;
        this.createdAt = LocalDateTime.now(); this.updatedAt = this.createdAt;
    }
    public String getId() { return id; }
    public String getPatientId() { return patientId; }
    public String getPharmacyId() { return pharmacyId; }
    public String getBatchId() { return batchId; }
    public String getPatientName() { return patientName; }
    public String getPharmacyName() { return pharmacyName; }
    public String getMedicineName() { return medicineName; }
    public String getStrength() { return strength; }
    public String getBatchNumber() { return batchNumber; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public Integer getQuantity() { return quantity; }
    public ReservationStatus getStatus() { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public String getNote() { return note; }
    public void setStatus(ReservationStatus status) { this.status = status; this.updatedAt = LocalDateTime.now(); }
}
