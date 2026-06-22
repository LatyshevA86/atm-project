package ru.otus.security.jwt;

import java.time.Duration;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "jwt")
public class JwtProperties {

    private String secret = "change-me-in-production-min-32-chars";
    private Duration accessTokenTtl = Duration.ofHours(1);
}
