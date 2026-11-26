package in.aushadhisetu.pharmacy;

import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/pharmacies")
public class PharmacyController {
    private final PharmacyRepository pharmacies;
    public PharmacyController(PharmacyRepository pharmacies) { this.pharmacies = pharmacies; }
    @GetMapping public List<PharmacyView> list() {
        return pharmacies.findByVerifiedTrueOrderByNameAsc().stream().map(p -> new PharmacyView(p.getId(), p.getName(),
                p.getAddress(), p.getCity(), p.getState(), p.getPincode(), p.getLatitude(), p.getLongitude())).toList();
    }
    public record PharmacyView(String id, String name, String address, String city, String state, String pincode,
                               Double latitude, Double longitude) {}
}
