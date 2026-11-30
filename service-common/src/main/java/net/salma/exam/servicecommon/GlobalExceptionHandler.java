package net.salma.exam.servicecommon;

import net.salma.exam.commonapi.ResourceNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Traduit les erreurs métier (levées par les agrégats ou les gestionnaires de requêtes,
 * éventuellement enveloppées par Axon) en réponses HTTP lisibles.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(Exception.class)
    public ProblemDetail handle(Exception exception) {
        Throwable root = rootCause(exception);
        boolean notFound = isNotFound(exception);
        HttpStatus status = notFound ? HttpStatus.NOT_FOUND : HttpStatus.BAD_REQUEST;
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, root.getMessage());
        problem.setTitle(notFound ? "Ressource introuvable" : "Requête refusée");
        return problem;
    }

    private static boolean isNotFound(Throwable throwable) {
        for (Throwable t = throwable; t != null; t = t.getCause()) {
            if (t instanceof ResourceNotFoundException) {
                return true;
            }
            if (t.getMessage() != null && t.getMessage().contains("introuvable")) {
                return true;
            }
        }
        return false;
    }

    private static Throwable rootCause(Throwable throwable) {
        Throwable current = throwable;
        while (current.getCause() != null && current.getCause() != current) {
            current = current.getCause();
        }
        return current;
    }
}
