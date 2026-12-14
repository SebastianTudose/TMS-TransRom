package tms.api.exception;

import java.time.LocalDateTime;
import java.util.List;
import tms.domain.model.exception.BusinessRuleViolation;

/** Corpul JSON returnat la orice eroare a API-ului. */
public record ErrorResponse(int status, String eroare, String mesaj, List<BusinessRuleViolation> incalcari,
                            LocalDateTime moment) {
}
