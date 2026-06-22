package ru.otus.security.jwt;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.UUID;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.stereotype.Service;
import ru.otus.security.AuthenticatedUser;

@Service
@RequiredArgsConstructor
public class JwtService {

    public static final String USER_ID_CLAIM = "userId";

    private final JwtProperties jwtProperties;

    private JwtEncoder jwtEncoder;
    private JwtDecoder jwtDecoder;

    @jakarta.annotation.PostConstruct
    void init() {
        SecretKey secretKey = secretKey(jwtProperties.getSecret());
        this.jwtEncoder = new NimbusJwtEncoder(new com.nimbusds.jose.jwk.source.ImmutableSecret<>(secretKey));
        this.jwtDecoder = NimbusJwtDecoder.withSecretKey(secretKey)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();
    }

    public String generateToken(AuthenticatedUser user) {
        Instant now = Instant.now();
        Instant expiresAt = now.plus(jwtProperties.getAccessTokenTtl());
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("atm-project")
                .subject(user.username())
                .claim(USER_ID_CLAIM, user.id())
                .issuedAt(now)
                .expiresAt(expiresAt)
                .id(UUID.randomUUID().toString())
                .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        return jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }

    public long getAccessTokenTtlSeconds() {
        return jwtProperties.getAccessTokenTtl().toSeconds();
    }

    public AuthenticatedUser validateAndParse(String token) {
        Jwt jwt = jwtDecoder.decode(token);
        Long userId = jwt.getClaim(USER_ID_CLAIM);
        String username = jwt.getSubject();
        if (userId == null || username == null) {
            throw new IllegalArgumentException("Invalid JWT claims");
        }
        return AuthenticatedUser.builder()
                .id(userId)
                .username(username)
                .build();
    }

    private static SecretKey secretKey(String secret) {
        byte[] keyBytes = secret.getBytes(StandardCharsets.UTF_8);
        return new SecretKeySpec(keyBytes, "HmacSHA256");
    }
}
