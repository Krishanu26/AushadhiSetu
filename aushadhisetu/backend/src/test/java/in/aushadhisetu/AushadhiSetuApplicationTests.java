package in.aushadhisetu;

import in.aushadhisetu.medicine.Medicine;
import in.aushadhisetu.pharmacy.Pharmacy;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class AushadhiSetuApplicationTests {
    @Test void csvDomainObjectsKeepUUIDReferences() {
        Medicine medicine = new Medicine("Paracetamol", "Generic", "500 mg", "Tablet", false);
        Pharmacy pharmacy = new Pharmacy("owner-object-id", "Demo Pharmacy", "Main Road", "Siliguri",
                "West Bengal", "734001", 26.7, 88.4, true);
        assertEquals("Paracetamol", medicine.getName());
        assertEquals("owner-object-id", pharmacy.getOwnerId());
        assertTrue(pharmacy.isVerified());
    }
}
