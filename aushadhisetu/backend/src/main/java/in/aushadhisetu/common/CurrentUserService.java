package in.aushadhisetu.common;

import in.aushadhisetu.user.AppUser;
import in.aushadhisetu.user.AppUserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
public class CurrentUserService {
    private final AppUserRepository users;
    public CurrentUserService(AppUserRepository users) { this.users = users; }
    public AppUser require(Authentication authentication) {
        return users.findByEmailIgnoreCase(authentication.getName())
                .orElseThrow(() -> ApiException.notFound("User account was not found"));
    }
}
