package in.aushadhisetu.auth;

import in.aushadhisetu.storage.CsvFileStorage;
import in.aushadhisetu.common.ApiException;
import in.aushadhisetu.config.JwtService;
import in.aushadhisetu.user.AppUser;
import in.aushadhisetu.user.AppUserRepository;
import in.aushadhisetu.user.Role;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final AppUserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    public AuthService(AppUserRepository users, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.users = users; this.passwordEncoder = passwordEncoder; this.jwtService = jwtService;
    }
    public AuthDtos.AuthResponse register(AuthDtos.RegisterRequest request) {
        synchronized (CsvFileStorage.FILE_LOCK) {
                String email = request.email().trim().toLowerCase();
                if (users.existsByEmailIgnoreCase(email)) throw ApiException.conflict("An account with this email already exists");
                AppUser user = users.save(new AppUser(request.name().trim(), email, passwordEncoder.encode(request.password()), Role.PATIENT));
                return response(user);
    
        }
    }
    public AuthDtos.AuthResponse login(AuthDtos.LoginRequest request) {
        AppUser user = users.findByEmailIgnoreCase(request.email().trim())
                .orElseThrow(() -> ApiException.unauthorized("Email or password is incorrect"));
        if (!passwordEncoder.matches(request.password(), user.getPasswordHash()))
            throw ApiException.unauthorized("Email or password is incorrect");
        return response(user);
    }

    private AuthDtos.AuthResponse response(AppUser user) {
        return new AuthDtos.AuthResponse(jwtService.createToken(user.getEmail(), user.getRole().name()),
                new AuthDtos.UserResponse(user.getId(), user.getName(), user.getEmail(), user.getRole()));
    }
}
