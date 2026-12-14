package tms.api;

import org.springframework.stereotype.Component;
import tms.api.exception.NeautentificatException;
import tms.domain.model.entity.Utilizator;
import tms.domain.model.vo.AdresaEmail;
import tms.infrastructure.repository.UtilizatorRepository;

/**
 * Identifică utilizatorul care execută operația. Spring Security este opțional în Sprint 4, de aceea contul
 * este indicat prin antetul HTTP {@code X-Utilizator} (email). Autorizarea pe roluri (RB-39) rămâne în
 * {@code ValidationService}, apelat de serviciile de workflow.
 */
@Component
public class ActorResolver {

    public static final String ANTET = "X-Utilizator";

    private final UtilizatorRepository utilizatori;

    public ActorResolver(UtilizatorRepository utilizatori) { this.utilizatori = utilizatori; }

    public Utilizator rezolva(String email) {
        if (email == null || email.isBlank()) throw new NeautentificatException("Antetul " + ANTET + " lipsește");
        return utilizatori.findByEmail(new AdresaEmail(email.trim()))
                .orElseThrow(() -> new NeautentificatException("Cont necunoscut: " + email));
    }
}
