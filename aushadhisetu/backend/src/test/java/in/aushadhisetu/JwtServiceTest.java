package in.aushadhisetu;

import com.fasterxml.jackson.databind.ObjectMapper;
import in.aushadhisetu.config.JwtService;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {
    private final JwtService jwt = new JwtService("test-secret-that-is-long-enough-for-hmac-sha256", 30, new ObjectMapper());

    @Test void createsAndValidatesSignedToken() {
        String token = jwt.createToken("patient@example.test", "PATIENT");
        JwtService.TokenClaims claims = jwt.parseAndValidate(token);
        assertNotNull(claims);
        assertEquals("patient@example.test", claims.email());
        assertEquals("PATIENT", claims.role());
    }

    @Test void rejectsTamperedToken() {
        String token = jwt.createToken("patient@example.test", "PATIENT");
        String[] parts = token.split("\\.");
        String changedSignature = (parts[2].charAt(0) == 'a' ? "b" : "a") + parts[2].substring(1);
        String tampered = parts[0] + "." + parts[1] + "." + changedSignature;
        assertNull(jwt.parseAndValidate(tampered));
    }

    @Test void rejectsMalformedToken() {
        assertNull(jwt.parseAndValidate("not-a-jwt"));
    }
}
