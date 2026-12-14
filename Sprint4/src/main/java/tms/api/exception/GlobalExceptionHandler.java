package tms.api.exception;

import jakarta.validation.ConstraintViolationException;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import tms.domain.model.exception.BusinessRuleException;
import tms.domain.model.exception.BusinessRuleViolation;

/**
 * Transformă excepțiile în răspunsuri HTTP cu corp {@link ErrorResponse}.
 * Regulile de business (RB-xx) devin 403 (acces), 404 (inexistent) sau 422 (regulă încălcată).
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BusinessRuleException.class)
    public ResponseEntity<ErrorResponse> regulaDeBusiness(BusinessRuleException ex) {
        boolean acces = ex.hasCode("RB-39") || ex.hasCode("RB-40");
        boolean inexistent = ex.getMessage() != null && ex.getMessage().contains("nu există");
        HttpStatus status = inexistent ? HttpStatus.NOT_FOUND
                : acces ? HttpStatus.FORBIDDEN : HttpStatus.UNPROCESSABLE_ENTITY;
        return raspuns(status, ex.getMessage(), ex.getViolations());
    }

    @ExceptionHandler(ResursaNegasitaException.class)
    public ResponseEntity<ErrorResponse> negasit(ResursaNegasitaException ex) {
        return raspuns(HttpStatus.NOT_FOUND, ex.getMessage(), List.of());
    }

    @ExceptionHandler({NeautentificatException.class, MissingRequestHeaderException.class})
    public ResponseEntity<ErrorResponse> neautentificat(Exception ex) {
        String mesaj = ex instanceof MissingRequestHeaderException
                ? "Antetul X-Utilizator (email-ul contului) este obligatoriu" : ex.getMessage();
        return raspuns(HttpStatus.UNAUTHORIZED, mesaj, List.of());
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorResponse> validare(ConstraintViolationException ex) {
        List<BusinessRuleViolation> v = ex.getConstraintViolations().stream()
                .map(c -> new BusinessRuleViolation(c.getPropertyPath().toString(), c.getMessage())).toList();
        return raspuns(HttpStatus.UNPROCESSABLE_ENTITY, "Date invalide", v);
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class,
            IllegalArgumentException.class})
    public ResponseEntity<ErrorResponse> cerereInvalida(Exception ex) {
        return raspuns(HttpStatus.BAD_REQUEST, "Cerere invalidă: " + rezuma(ex), List.of());
    }

    @ExceptionHandler({OptimisticLockingFailureException.class, DataIntegrityViolationException.class})
    public ResponseEntity<ErrorResponse> conflict(Exception ex) {
        return raspuns(HttpStatus.CONFLICT, "Conflict de date: resursa a fost modificată sau încalcă o constrângere", List.of());
    }

    private static String rezuma(Exception ex) {
        String m = ex.getMostSpecificCause().getMessage();
        return m == null ? ex.getClass().getSimpleName() : m.lines().findFirst().orElse(m);
    }

    private static ResponseEntity<ErrorResponse> raspuns(HttpStatus status, String mesaj, List<BusinessRuleViolation> v) {
        return ResponseEntity.status(status)
                .body(new ErrorResponse(status.value(), status.getReasonPhrase(), mesaj, v, LocalDateTime.now()));
    }
}
