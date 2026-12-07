package elmifdali.beneficiaryservice.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class ApiExceptionHandler {

    /** prefixe ajoute par Axon Server aux exceptions distantes */
    private static final String PREFIX = "remote message handling component: ";

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> handle(Exception exception) {
        Throwable root = exception;
        while (root.getCause() != null && root.getCause() != root) {
            root = root.getCause();
        }
        String message = root.getMessage() == null ? exception.getMessage() : root.getMessage();
        if (message != null && message.contains(PREFIX)) {
            message = message.substring(message.indexOf(PREFIX) + PREFIX.length());
        }
        HttpStatus status = message != null && message.contains("introuvable")
                ? HttpStatus.NOT_FOUND : HttpStatus.BAD_REQUEST;
        return ResponseEntity.status(status).body(Map.of("error", message == null ? "Erreur" : message));
    }
}
