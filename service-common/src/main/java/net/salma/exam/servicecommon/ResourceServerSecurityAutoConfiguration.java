package net.salma.exam.servicecommon;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.autoconfigure.security.oauth2.resource.servlet.OAuth2ResourceServerAutoConfiguration;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Chaque micro-service est un serveur de ressources OAuth2 : il vérifie la signature du jeton JWT
 * émis par Keycloak (clés publiques lues sur {@code jwk-set-uri}) et applique les règles suivantes :
 * <ul>
 *     <li>lectures (GET) : rôles USER ou ADMIN ;</li>
 *     <li>écritures sur {@code app.security.user-command-paths} (POST) : rôles USER ou ADMIN ;</li>
 *     <li>toutes les autres écritures : rôle ADMIN.</li>
 * </ul>
 */
@AutoConfiguration(before = {SecurityAutoConfiguration.class, OAuth2ResourceServerAutoConfiguration.class})
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
@EnableWebSecurity
@EnableConfigurationProperties(AppSecurityProperties.class)
@Import({GlobalExceptionHandler.class, OpenApiSecurityConfiguration.class})
public class ResourceServerSecurityAutoConfiguration {

    private static final String[] PUBLIC_PATHS = {
            "/actuator/**", "/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**", "/error"
    };

    @Bean
    SecurityFilterChain resourceServerFilterChain(HttpSecurity http, AppSecurityProperties properties)
            throws Exception {
        http.csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()));

        if (!properties.isEnabled()) {
            http.authorizeHttpRequests(auth -> auth.anyRequest().permitAll());
            return http.build();
        }

        http.authorizeHttpRequests(auth -> {
                    auth.requestMatchers(PUBLIC_PATHS).permitAll();
                    auth.requestMatchers(HttpMethod.OPTIONS, "/**").permitAll();
                    properties.getUserCommandPaths().forEach(path ->
                            auth.requestMatchers(HttpMethod.POST, path).hasAnyRole("USER", "ADMIN"));
                    auth.requestMatchers(HttpMethod.GET, "/**").hasAnyRole("USER", "ADMIN");
                    auth.anyRequest().hasRole("ADMIN");
                })
                .oauth2ResourceServer(oauth2 -> oauth2.jwt(jwt ->
                        jwt.jwtAuthenticationConverter(new KeycloakJwtAuthenticationConverter())));
        return http.build();
    }
}
