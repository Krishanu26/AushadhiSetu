package in.aushadhisetu.reservation;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public final class ReservationDtos {
    private ReservationDtos() {}
    public record CreateRequest(@NotBlank String batchId, @NotNull @Min(1) @Max(20) Integer quantity,
                                @Size(max = 240) String note) {}
    public record StatusRequest(@NotNull ReservationStatus status) {}
    public record ReservationResponse(String id, String patientName, String pharmacyName, String medicineName,
                                      String strength, String batchNumber, Integer quantity, BigDecimal unitPrice,
                                      ReservationStatus status, LocalDateTime createdAt, LocalDateTime updatedAt,
                                      String note) {}
}
