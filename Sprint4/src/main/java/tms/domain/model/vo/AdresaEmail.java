package tms.domain.model.vo;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/** Obiect valoare: adresă de email. */
public record AdresaEmail(
        @NotBlank(message = "RB-01: Adresa de email este obligatorie")
        @Email(message = "RB-01: Format de email invalid")
        String valoare) {

    /** Serializat ca simplu șir de caractere în JSON (ex. "ion@firma.ro"). */
    @JsonValue
    @Override
    public String valoare() { return valoare; }

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static AdresaEmail dinJson(String valoare) { return new AdresaEmail(valoare); }
}
