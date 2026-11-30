package net.salma.exam.servicecommon;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

/**
 * Réglages de sécurité communs (préfixe {@code app.security}).
 */
@ConfigurationProperties(prefix = "app.security")
public class AppSecurityProperties {

    /** Active la vérification des jetons JWT émis par Keycloak. */
    private boolean enabled = true;

    /** Chemins accessibles en POST au rôle USER (par défaut, toute écriture exige ADMIN). */
    private List<String> userCommandPaths = new ArrayList<>();

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public List<String> getUserCommandPaths() {
        return userCommandPaths;
    }

    public void setUserCommandPaths(List<String> userCommandPaths) {
        this.userCommandPaths = userCommandPaths;
    }
}
