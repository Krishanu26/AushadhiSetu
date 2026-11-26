package in.aushadhisetu.user;

import in.aushadhisetu.storage.CsvCrudRepository;
import java.util.Optional;

public interface AppUserRepository extends CsvCrudRepository<AppUser> {
    Optional<AppUser> findByEmailIgnoreCase(String email);
    long countByRole(Role role);
    boolean existsByEmailIgnoreCase(String email);
}
