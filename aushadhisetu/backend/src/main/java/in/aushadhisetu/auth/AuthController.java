package in.aushadhisetu.auth;

import in.aushadhisetu.common.ApiException;
import in.aushadhisetu.user.AppUserRepository;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;
    private final AppUserRepository users;
    public AuthController(AuthService authService, AppUserRepository users) { this.authService = authService; this.users = users; }
    @PostMapping("/register") public AuthDtos.AuthResponse register(@Valid @RequestBody AuthDtos.RegisterRequest request) { return authService.register(request); }
    @PostMapping("/login") public AuthDtos.AuthResponse login(@Valid @RequestBody AuthDtos.LoginRequest request) { return authService.login(request); }
    @GetMapping("/me") public AuthDtos.UserResponse me(Authentication authentication) {
        var user = users.findByEmailIgnoreCase(authentication.getName()).orElseThrow(() -> ApiException.notFound("User account was not found"));
        return new AuthDtos.UserResponse(user.getId(), user.getName(), user.getEmail(), user.getRole());
    }
    @PostMapping("/logout") public Map<String, String> logout() { return Map.of("message", "Signed out. Remove the local access token."); }
}
