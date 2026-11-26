package in.aushadhisetu.inventory;

import in.aushadhisetu.storage.CsvFileStorage;
import in.aushadhisetu.common.ApiException;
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
import java.util.*;

@Service
public class InventoryService {
    private final InventoryBatchRepository batches;
    private final MedicineRepository medicines;
    private final PharmacyRepository pharmacies;
    private final StockMovementRepository movements;
    public InventoryService(InventoryBatchRepository batches, MedicineRepository medicines,
                            PharmacyRepository pharmacies, StockMovementRepository movements) {
        this.batches = batches; this.medicines = medicines; this.pharmacies = pharmacies; this.movements = movements;
    }
    public List<InventoryDtos.InventoryResponse> search(String q, String city) {
        String cleanQuery = q == null ? "" : q.trim().toLowerCase(Locale.ROOT);
        String cleanCity = city == null ? "" : city.trim().toLowerCase(Locale.ROOT);
        List<InventoryBatch> available = batches.findByQuantityGreaterThanAndExpiryDateAfterOrderByUpdatedAtDesc(0, LocalDate.now());
        Set<String> medicineIds = new HashSet<>(); Set<String> pharmacyIds = new HashSet<>();
        available.forEach(b -> { medicineIds.add(b.getMedicineId()); pharmacyIds.add(b.getPharmacyId()); });
        Map<String, Medicine> medicineMap = new HashMap<>();
        medicines.findAllById(medicineIds).forEach(m -> medicineMap.put(m.getId(), m));
        Map<String, Pharmacy> pharmacyMap = new HashMap<>();
        pharmacies.findAllById(pharmacyIds).forEach(p -> pharmacyMap.put(p.getId(), p));
        return available.stream().filter(b -> {
            Medicine m = medicineMap.get(b.getMedicineId()); Pharmacy p = pharmacyMap.get(b.getPharmacyId());
            if (m == null || p == null || !p.isVerified()) return false;
            boolean matchesQuery = cleanQuery.isBlank() || m.getName().toLowerCase(Locale.ROOT).contains(cleanQuery)
                    || m.getBrand().toLowerCase(Locale.ROOT).contains(cleanQuery)
                    || m.getStrength().toLowerCase(Locale.ROOT).contains(cleanQuery);
            boolean matchesCity = cleanCity.isBlank() || p.getCity().toLowerCase(Locale.ROOT).contains(cleanCity)
                    || p.getPincode().equalsIgnoreCase(cleanCity);
            return matchesQuery && matchesCity;
        }).sorted(Comparator.comparing((InventoryBatch b) -> medicineMap.get(b.getMedicineId()).getName(), String.CASE_INSENSITIVE_ORDER)
                .thenComparing(b -> pharmacyMap.get(b.getPharmacyId()).getName(), String.CASE_INSENSITIVE_ORDER))
                .map(b -> toResponse(b, pharmacyMap.get(b.getPharmacyId()), medicineMap.get(b.getMedicineId()))).toList();
    }
    public List<InventoryDtos.InventoryResponse> listForOwner(AppUser user) {
        Pharmacy pharmacy = requirePharmacy(user);
        return batches.findByPharmacyIdOrderByUpdatedAtDesc(pharmacy.getId()).stream()
                .map(b -> toResponse(b, pharmacy, requireMedicine(b.getMedicineId()))).toList();
    }
    public InventoryDtos.InventoryResponse addBatch(AppUser user, InventoryDtos.AddBatchRequest request) {
        synchronized (CsvFileStorage.FILE_LOCK) {
                Pharmacy pharmacy = requirePharmacy(user);
                Medicine medicine = requireMedicine(request.medicineId());
                InventoryBatch batch = batches.save(new InventoryBatch(pharmacy.getId(), medicine.getId(), request.batchNumber().trim(),
                        request.expiryDate(), request.quantity(), request.mrp()));
                movements.save(new StockMovement(pharmacy, medicine, batch, MovementType.STOCK_ADDED,
                        request.quantity(), user.getEmail(), "New medicine batch added"));
                return toResponse(batch, pharmacy, medicine);
    
        }
    }
    public InventoryDtos.InventoryResponse adjustStock(AppUser user, String batchId, InventoryDtos.AdjustStockRequest request) {
        synchronized (CsvFileStorage.FILE_LOCK) {
                Pharmacy pharmacy = requirePharmacy(user);
                InventoryBatch batch = batches.findByIdAndPharmacyId(batchId, pharmacy.getId())
                        .orElseThrow(() -> ApiException.notFound("Inventory batch was not found in your pharmacy"));
                int updated = batch.getQuantity() + request.quantityDelta();
                if (updated < 0) throw ApiException.badRequest("Stock cannot become negative");
                if (request.quantityDelta() == 0) throw ApiException.badRequest("Enter a non-zero stock adjustment");
                batch.setQuantity(updated);
                batch = batches.save(batch);
                Medicine medicine = requireMedicine(batch.getMedicineId());
                movements.save(new StockMovement(pharmacy, medicine, batch, MovementType.STOCK_ADJUSTED,
                        request.quantityDelta(), user.getEmail(), request.note() == null ? "Manual stock adjustment" : request.note().trim()));
                return toResponse(batch, pharmacy, medicine);
    
        }
    }

    public Pharmacy requirePharmacy(AppUser user) {
        if (user.getRole() != Role.PHARMACY && user.getRole() != Role.ADMIN)
            throw ApiException.forbidden("A pharmacy account is required for this action");
        if (user.getRole() == Role.ADMIN) throw ApiException.badRequest("Choose a pharmacy account to manage inventory in this demo");
        return pharmacies.findByOwnerId(user.getId()).orElseThrow(() -> ApiException.notFound("Your pharmacy profile is not configured"));
    }

    private Medicine requireMedicine(String id) {
        return medicines.findById(id).orElseThrow(() -> ApiException.notFound("Medicine was not found"));
    }

    private InventoryDtos.InventoryResponse toResponse(InventoryBatch b, Pharmacy p, Medicine m) {
        return new InventoryDtos.InventoryResponse(b.getId(), p.getId(), p.getName(), p.getAddress(), p.getCity(),
                p.getState(), p.getPincode(), m.getId(), m.getName(), m.getBrand(), m.getStrength(),
                m.getDosageForm(), b.getQuantity(), b.getMrp(), b.getBatchNumber(), b.getExpiryDate(),
                b.getUpdatedAt(), m.isPrescriptionRequired());
    }
}
