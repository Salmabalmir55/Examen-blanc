package net.salma.exam.servicecommon;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import java.util.Collection;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Transforme un jeton Keycloak en authentification Spring : les rôles du realm
 * ({@code realm_access.roles}) et du client ({@code resource_access.*.roles}) deviennent des {@code ROLE_*}.
 */
public class KeycloakJwtAuthenticationConverter implements Converter<Jwt, AbstractAuthenticationToken> {

    @Override
    public AbstractAuthenticationToken convert(Jwt jwt) {
        String username = jwt.getClaimAsString("preferred_username");
        return new JwtAuthenticationToken(jwt, extractAuthorities(jwt), username != null ? username : jwt.getSubject());
    }

    static Collection<GrantedAuthority> extractAuthorities(Jwt jwt) {
        Set<GrantedAuthority> authorities = new HashSet<>();
        addRoles(jwt.getClaimAsMap("realm_access"), authorities);
        Map<String, Object> resourceAccess = jwt.getClaimAsMap("resource_access");
        if (resourceAccess != null) {
            resourceAccess.values().forEach(client -> {
                if (client instanceof Map<?, ?> map) {
                    addRoles(map, authorities);
                }
            });
        }
        return authorities;
    }

    private static void addRoles(Map<?, ?> claim, Set<GrantedAuthority> authorities) {
        if (claim != null && claim.get("roles") instanceof Collection<?> roles) {
            roles.forEach(role -> authorities.add(new SimpleGrantedAuthority("ROLE_" + role)));
        }
    }
}
