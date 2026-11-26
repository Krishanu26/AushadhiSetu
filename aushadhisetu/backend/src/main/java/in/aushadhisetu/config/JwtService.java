package in.aushadhisetu.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;

@Service
public class JwtService {
    private final byte[] secret;
    private final long expirationMinutes;
    private final ObjectMapper mapper;
    private static final Base64.Encoder ENCODER = Base64.getUrlEncoder().withoutPadding();
    private static final Base64.Decoder DECODER = Base64.getUrlDecoder();

    public JwtService(@Value("${app.jwt.secret}") String secret,
                      @Value("${app.jwt.expiration-minutes:720}") long expirationMinutes,
                      ObjectMapper mapper) {
        if (secret == null || secret.length() < 32) throw new IllegalArgumentException("JWT secret must contain at least 32 characters");
        this.secret = secret.getBytes(StandardCharsets.UTF_8);
        this.expirationMinutes = expirationMinutes;
        this.mapper = mapper;
    }

    public String createToken(String email, String role) {
        try {
            String header = ENCODER.encodeToString("{\"alg\":\"HS256\",\"typ\":\"JWT\"}".getBytes(StandardCharsets.UTF_8));
            long expires = Instant.now().plusSeconds(expirationMinutes * 60).getEpochSecond();
            byte[] payloadBytes = mapper.writeValueAsBytes(Map.of("sub", email, "role", role, "iat", Instant.now().getEpochSecond(), "exp", expires));
            String payload = ENCODER.encodeToString(payloadBytes);
            String unsigned = header + "." + payload;
            return unsigned + "." + ENCODER.encodeToString(sign(unsigned));
        } catch (Exception ex) {
            throw new IllegalStateException("Could not create authentication token", ex);
        }
    }

    public TokenClaims parseAndValidate(String token) {
        try {
            String[] parts = token.split("\\.");
            if (parts.length != 3) return null;
            String unsigned = parts[0] + "." + parts[1];
            byte[] expected = sign(unsigned);
            byte[] actual = DECODER.decode(parts[2]);
            if (!java.security.MessageDigest.isEqual(expected, actual)) return null;
            Map<?, ?> claims = mapper.readValue(DECODER.decode(parts[1]), Map.class);
            String email = (String) claims.get("sub");
            String role = (String) claims.get("role");
            Number exp = (Number) claims.get("exp");
            if (email == null || role == null || exp == null || exp.longValue() <= Instant.now().getEpochSecond()) return null;
            return new TokenClaims(email, role);
        } catch (Exception ex) {
            return null;
        }
    }

    private byte[] sign(String value) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(secret, "HmacSHA256"));
        return mac.doFinal(value.getBytes(StandardCharsets.UTF_8));
    }

    public record TokenClaims(String email, String role) {}
}
