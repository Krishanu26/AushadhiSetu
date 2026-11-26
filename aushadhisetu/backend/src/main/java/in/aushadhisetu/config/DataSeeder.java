package in.aushadhisetu.config;

import in.aushadhisetu.inventory.InventoryBatch;
import in.aushadhisetu.inventory.InventoryBatchRepository;
import in.aushadhisetu.medicine.Medicine;
import in.aushadhisetu.medicine.MedicineRepository;
import in.aushadhisetu.pharmacy.Pharmacy;
import in.aushadhisetu.pharmacy.PharmacyRepository;
import in.aushadhisetu.reservation.Reservation;
import in.aushadhisetu.reservation.ReservationRepository;
import in.aushadhisetu.stock.MovementType;
import in.aushadhisetu.stock.StockMovement;
import in.aushadhisetu.stock.StockMovementRepository;
import in.aushadhisetu.user.AppUser;
import in.aushadhisetu.user.AppUserRepository;
import in.aushadhisetu.user.Role;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Configuration
public class DataSeeder {
    @Bean CommandLineRunner seedDemoData(AppUserRepository users, PharmacyRepository pharmacies,
                                         MedicineRepository medicines, InventoryBatchRepository batches,
                                         StockMovementRepository movements, ReservationRepository reservations,
                                         PasswordEncoder encoder) {
        return args -> {
            if (users.count() > 0) return;
            AppUser patient = users.save(new AppUser("Aarav Sharma", "patient@aushadhi.in", encoder.encode("Patient@123"), Role.PATIENT));
            AppUser pharmacyOwner = users.save(new AppUser("Priya Pharmacy", "pharmacy@aushadhi.in", encoder.encode("Pharmacy@123"), Role.PHARMACY));
            users.save(new AppUser("System Admin", "admin@aushadhi.in", encoder.encode("Admin@123"), Role.ADMIN));
            AppUser pharmacyOwnerTwo = users.save(new AppUser("City Medicos", "pharmacy2@aushadhi.in", encoder.encode("Pharmacy@123"), Role.PHARMACY));

            Pharmacy p1 = pharmacies.save(new Pharmacy(pharmacyOwner.getId(), "NorthPoint Pharmacy", "Demo Market Road, Pradhan Nagar", "Siliguri", "West Bengal", "734003", 26.7190, 88.4080, true));
            Pharmacy p2 = pharmacies.save(new Pharmacy(pharmacyOwnerTwo.getId(), "CityCare Medical Store", "Demo Station Road, Hakim Para", "Siliguri", "West Bengal", "734001", 26.7145, 88.4290, true));

            List<Medicine> catalog = medicines.saveAll(List.of(
                new Medicine("Paracetamol", "Generic", "500 mg", "Tablet", false),
                new Medicine("Paracetamol", "Generic", "650 mg", "Tablet", false),
                new Medicine("Cetirizine", "Generic", "10 mg", "Tablet", false),
                new Medicine("ORS", "WHO Formula", "21.8 g", "Sachet", false),
                new Medicine("Azithromycin", "Generic", "500 mg", "Tablet", true),
                new Medicine("Metformin", "Generic", "500 mg", "Tablet", true),
                new Medicine("Amlodipine", "Generic", "5 mg", "Tablet", true),
                new Medicine("Pantoprazole", "Generic", "40 mg", "Tablet", true),
                new Medicine("Vitamin C", "Generic", "500 mg", "Tablet", false),
                new Medicine("Saline Nasal Spray", "Generic", "0.9%", "Spray", false)
            ));
            int index = 0; InventoryBatch sampleReservationBatch = null; Medicine sampleMedicine = null;
            for (Medicine medicine : catalog) {
                int q1 = 24 - (index % 4) * 4;
                int q2 = 10 + (index % 5) * 3;
                InventoryBatch batchOne = batches.save(new InventoryBatch(p1.getId(), medicine.getId(), "NP-26-" + (1000 + index),
                        LocalDate.now().plusMonths(10 + index), q1, new BigDecimal("32.00").add(new BigDecimal(index * 4))));
                movements.save(new StockMovement(p1, medicine, batchOne, MovementType.STOCK_ADDED, q1,
                        "system@aushadhi.in", "Demo inventory opening balance"));
                if (index == 0) { sampleReservationBatch = batchOne; sampleMedicine = medicine; }
                if (index % 2 == 0 || index < 4) {
                    InventoryBatch batchTwo = batches.save(new InventoryBatch(p2.getId(), medicine.getId(), "CC-26-" + (2000 + index),
                            LocalDate.now().plusMonths(12 + index), q2, new BigDecimal("30.00").add(new BigDecimal(index * 5))));
                    movements.save(new StockMovement(p2, medicine, batchTwo, MovementType.STOCK_ADDED, q2,
                            "system@aushadhi.in", "Demo inventory opening balance"));
                }
                index++;
            }
            if (sampleReservationBatch != null && sampleMedicine != null) {
                sampleReservationBatch.setQuantity(sampleReservationBatch.getQuantity() - 1);
                sampleReservationBatch = batches.save(sampleReservationBatch);
                Reservation sample = reservations.save(new Reservation(patient, p1, sampleReservationBatch, sampleMedicine, 1,
                        "Seeded example reservation — use it to explore the pickup workflow"));
                movements.save(new StockMovement(p1, sampleMedicine, sampleReservationBatch,
                        MovementType.RESERVED, -1, patient.getEmail(), "Seeded example reservation " + sample.getId()));
            }
        };
    }
}
