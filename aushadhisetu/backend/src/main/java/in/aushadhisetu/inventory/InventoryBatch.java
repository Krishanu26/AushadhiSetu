package in.aushadhisetu.inventory;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class InventoryBatch {
    private String id;
    private String pharmacyId;
    private String medicineId;
    private String batchNumber;
    private LocalDate expiryDate;
    private Integer quantity;
    private BigDecimal mrp;
    private LocalDateTime updatedAt;

    protected InventoryBatch() {}
    public InventoryBatch(String pharmacyId, String medicineId, String batchNumber, LocalDate expiryDate, Integer quantity, BigDecimal mrp) {
        this.id = java.util.UUID.randomUUID().toString();
        this.pharmacyId = pharmacyId; this.medicineId = medicineId; this.batchNumber = batchNumber;
        this.expiryDate = expiryDate; this.quantity = quantity; this.mrp = mrp;
        this.updatedAt = LocalDateTime.now();
    }
    public String getId() { return id; }
    public String getPharmacyId() { return pharmacyId; }
    public String getMedicineId() { return medicineId; }
    public String getBatchNumber() { return batchNumber; }
    public LocalDate getExpiryDate() { return expiryDate; }
    public Integer getQuantity() { return quantity; }
    public BigDecimal getMrp() { return mrp; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; this.updatedAt = LocalDateTime.now(); }
}
