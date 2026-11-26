package in.aushadhisetu.user;

import in.aushadhisetu.common.ApiException;
import in.aushadhisetu.storage.AbstractCsvRepository;
import in.aushadhisetu.storage.CsvFileStorage;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public class CsvAppUserRepository extends AbstractCsvRepository<AppUser> implements AppUserRepository {
    public CsvAppUserRepository(CsvFileStorage storage) { super(storage, AppUser.class, "users.csv"); }
    @Override public AppUser save(AppUser user) {
        Optional<AppUser> duplicate = findByEmailIgnoreCase(user.getEmail());
        if (duplicate.isPresent() && !duplicate.get().getId().equals(user.getId())) throw ApiException.conflict("An account with this email already exists");
        return super.save(user);
    }
    @Override public Optional<AppUser> findByEmailIgnoreCase(String email) {
        return findAll().stream().filter(u -> u.getEmail().equalsIgnoreCase(email)).findFirst();
    }
    @Override public long countByRole(Role role) { return findAll().stream().filter(u -> u.getRole() == role).count(); }
    @Override public boolean existsByEmailIgnoreCase(String email) { return findByEmailIgnoreCase(email).isPresent(); }
}
