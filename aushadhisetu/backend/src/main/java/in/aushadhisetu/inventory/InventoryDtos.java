package in.aushadhisetu.inventory;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public final class InventoryDtos {
    private InventoryDtos() {}
    public record InventoryResponse(String batchId, String pharmacyId, String pharmacyName, String address,
                                    String city, String state, String pincode, String medicineId,
                                    String medicineName, String brand, String strength, String dosageForm,
                                    Integer quantity, BigDecimal mrp, String batchNumber,
                                    LocalDate expiryDate, LocalDateTime updatedAt, boolean prescriptionRequired) {}
    public record AddBatchRequest(@NotBlank String medicineId, @NotBlank @Size(max = 60) String batchNumber,
                                  @NotNull @Future LocalDate expiryDate, @NotNull @Min(1) @Max(100000) Integer quantity,
                                  @NotNull @DecimalMin("0.01") @Digits(integer = 8, fraction = 2) BigDecimal mrp) {}
    public record AdjustStockRequest(@NotNull @Min(-100000) @Max(100000) Integer quantityDelta,
                                     @Size(max = 240) String note) {}
}
