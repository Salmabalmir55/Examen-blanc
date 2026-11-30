package net.salma.exam.commonapi;

/**
 * Levée par un gestionnaire de requêtes quand la ressource demandée n'existe pas.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
