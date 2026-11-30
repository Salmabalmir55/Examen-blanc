package net.salma.exam.servicecommon;

import org.junit.jupiter.api.Test;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class KeycloakJwtAuthenticationConverterTest {

    @Test
    void convertitLesRolesDuRealmEtDuClientEnAutorites() {
        Jwt jwt = Jwt.withTokenValue("token")
                .header("alg", "RS256")
                .subject("123")
                .claim("preferred_username", "admin1")
                .claim("realm_access", Map.of("roles", List.of("ADMIN", "USER")))
                .claim("resource_access", Map.of("ecom-frontend", Map.of("roles", List.of("REPORTING"))))
                .issuedAt(Instant.now())
                .expiresAt(Instant.now().plusSeconds(60))
                .build();

        var authentication = new KeycloakJwtAuthenticationConverter().convert(jwt);

        assertThat(authentication.getName()).isEqualTo("admin1");
        assertThat(authentication.getAuthorities()).extracting(GrantedAuthority::getAuthority)
                .containsExactlyInAnyOrder("ROLE_ADMIN", "ROLE_USER", "ROLE_REPORTING");
    }

    @Test
    void jetonSansRoleDonneAucuneAutorite() {
        Jwt jwt = Jwt.withTokenValue("token").header("alg", "RS256").subject("42").build();

        var authentication = new KeycloakJwtAuthenticationConverter().convert(jwt);

        assertThat(authentication.getName()).isEqualTo("42");
        assertThat(authentication.getAuthorities()).isEmpty();
    }
}
