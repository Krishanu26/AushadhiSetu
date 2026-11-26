package in.aushadhisetu.medicine;

import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/catalog/medicines")
public class MedicineController {
    private final MedicineRepository medicines;
    public MedicineController(MedicineRepository medicines) { this.medicines = medicines; }
    @GetMapping public List<MedicineView> list(@RequestParam(defaultValue = "") String q) {
        String value = q.trim();
        List<Medicine> found = value.isBlank() ? medicines.findAll().stream().limit(30).toList()
                : medicines.findTop30ByNameContainingIgnoreCaseOrBrandContainingIgnoreCaseOrderByNameAsc(value, value);
        return found.stream().map(m -> new MedicineView(m.getId(), m.getName(), m.getBrand(), m.getStrength(), m.getDosageForm(), m.isPrescriptionRequired())).toList();
    }
    public record MedicineView(String id, String name, String brand, String strength, String dosageForm, boolean prescriptionRequired) {}
}
