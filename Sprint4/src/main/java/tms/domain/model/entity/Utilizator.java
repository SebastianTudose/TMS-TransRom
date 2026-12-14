package tms.domain.model.entity;

import com.fasterxml.jackson.annotation.*;

import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import tms.domain.model.enums.Rol;
import tms.domain.model.vo.AdresaEmail;
import tms.infrastructure.persistence.converter.AdresaEmailConverter;

/** Entitate abstractă: date comune de identificare și autentificare. Fiecare cont are un singur rol. */
@Entity
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.EXISTING_PROPERTY, property = "rol", visible = false)
@JsonSubTypes({
        @JsonSubTypes.Type(value = Administrator.class, name = "ADMINISTRATOR"),
        @JsonSubTypes.Type(value = Dispecer.class, name = "DISPECER"),
        @JsonSubTypes.Type(value = Contabil.class, name = "CONTABIL"),
        @JsonSubTypes.Type(value = Sofer.class, name = "SOFER")})
@JsonRootName("utilizator")
@JsonIgnoreProperties(value = {"rol"}, allowGetters = true, ignoreUnknown = true)
@Table(name = "utilizator", uniqueConstraints = @UniqueConstraint(name = "uk_utilizator_email", columnNames = "email"))
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "rol", discriminatorType = DiscriminatorType.STRING, length = 20)
public abstract class Utilizator extends AbstractEntity {

    @NotBlank(message = "RB-02: Numele este obligatoriu")
    private String nume;

    @NotBlank(message = "RB-02: Prenumele este obligatoriu")
    private String prenume;

    @NotNull(message = "RB-02: Adresa de email este obligatorie")
    @Valid
    @Convert(converter = AdresaEmailConverter.class)
    @Column(name = "email", nullable = false, length = 254)
    private AdresaEmail email;

    @NotBlank(message = "RB-02: Datele de autentificare sunt obligatorii")
    @Column(name = "hash_parola", length = 100)
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)   // hash-ul parolei nu se expune niciodată în răspunsuri
    private String hashParola;

    private boolean activ = true;

    public String getNume() { return nume; }
    public void setNume(String nume) { this.nume = nume; }

    public String getPrenume() { return prenume; }
    public void setPrenume(String prenume) { this.prenume = prenume; }

    public AdresaEmail getEmail() { return email; }
    public void setEmail(AdresaEmail email) { this.email = email; }

    public String getHashParola() { return hashParola; }
    public void setHashParola(String hashParola) { this.hashParola = hashParola; }

    public boolean isActiv() { return activ; }
    public void setActiv(boolean activ) { this.activ = activ; }

    public abstract Rol getRol();

}
