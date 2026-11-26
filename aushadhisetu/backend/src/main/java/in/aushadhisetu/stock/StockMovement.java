package in.aushadhisetu.stock;

import in.aushadhisetu.inventory.InventoryBatch;
import in.aushadhisetu.medicine.Medicine;
import in.aushadhisetu.pharmacy.Pharmacy;
import java.time.LocalDateTime;

/** Append-only stock event with readable snapshots for efficient activity feeds. */
public class StockMovement {
    private String id;
    private String pharmacyId;
    private String pharmacyName;
    private String medicineId;
    private String medicineName;
    private String batchId;
    private MovementType type;
    private Integer quantityDelta;
    private String actorEmail;
    private String note;
    private LocalDateTime createdAt;

    protected StockMovement() {}
    public StockMovement(Pharmacy pharmacy, Medicine medicine, InventoryBatch batch, MovementType type,
                         Integer quantityDelta, String actorEmail, String note) {
        this.id = java.util.UUID.randomUUID().toString();
        this.pharmacyId = pharmacy.getId(); this.pharmacyName = pharmacy.getName();
        this.medicineId = medicine.getId(); this.medicineName = medicine.getName();
        this.batchId = batch == null ? null : batch.getId(); this.type = type;
        this.quantityDelta = quantityDelta; this.actorEmail = actorEmail; this.note = note;
        this.createdAt = LocalDateTime.now();
    }
    public String getId() { return id; }
    public String getPharmacyId() { return pharmacyId; }
    public String getPharmacyName() { return pharmacyName; }
    public String getMedicineId() { return medicineId; }
    public String getMedicineName() { return medicineName; }
    public String getType() { return type.name(); }
    public Integer getQuantityDelta() { return quantityDelta; }
    public String getActorEmail() { return actorEmail; }
    public String getNote() { return note; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
