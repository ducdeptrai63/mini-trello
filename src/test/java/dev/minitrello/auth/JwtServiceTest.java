package dev.minitrello.auth;

import static org.assertj.core.api.Assertions.assertThat;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import java.nio.charset.StandardCharsets;
import java.time.temporal.ChronoUnit;
import java.util.UUID;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

class JwtServiceTest {

  private JwtService jwtService;
  private JwtDecoder jwtDecoder;

  @BeforeEach
  void setUp() {
    SecretKey key =
        new SecretKeySpec(
            "test-secret-for-jwt-unit-tests-only-123456789".getBytes(StandardCharsets.UTF_8),
            "HmacSHA256");

    JwtEncoder encoder = new NimbusJwtEncoder(new ImmutableSecret<>(key));

    jwtDecoder = NimbusJwtDecoder.withSecretKey(key).build();

    jwtService = new JwtService(encoder);
  }

  @Test
  void createAccessTokenContainsCorrectSubjectAndExpiresIn15Minutes() {
    UUID userId = UUID.randomUUID();

    String token = jwtService.createAccessToken(userId);

    Jwt jwt = jwtDecoder.decode(token);

    assertThat(jwt.getSubject()).isEqualTo(userId.toString());

    assertThat(jwt.getExpiresAt()).isEqualTo(jwt.getIssuedAt().plus(15, ChronoUnit.MINUTES));
  }
}
