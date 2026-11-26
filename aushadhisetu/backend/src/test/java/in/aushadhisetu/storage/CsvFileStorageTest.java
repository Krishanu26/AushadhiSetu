package in.aushadhisetu.storage;

import in.aushadhisetu.user.AppUser;
import in.aushadhisetu.user.Role;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CsvFileStorageTest {
    @TempDir Path temporaryDirectory;

    @Test void writesAndReadsQuotedCsvFieldsAndTypedValues() {
        CsvFileStorage storage = new CsvFileStorage(temporaryDirectory.toString());
        AppUser user = new AppUser("Aarav, Sharma", "aarav@example.test", "bcrypt-hash", Role.PATIENT);

        storage.writeAll("users.csv", AppUser.class, List.of(user));
        List<AppUser> loaded = storage.readAll("users.csv", AppUser.class);

        assertEquals(1, loaded.size());
        assertEquals(user.getId(), loaded.get(0).getId());
        assertEquals("Aarav, Sharma", loaded.get(0).getName());
        assertEquals("aarav@example.test", loaded.get(0).getEmail());
        assertEquals(Role.PATIENT, loaded.get(0).getRole());
        assertNotNull(loaded.get(0).getCreatedAt());
    }
}
