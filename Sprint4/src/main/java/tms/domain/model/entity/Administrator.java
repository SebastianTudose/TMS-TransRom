package tms.domain.model.entity;

import com.fasterxml.jackson.annotation.*;

import jakarta.persistence.*;
import tms.domain.model.enums.Rol;

/** Utilizator cu rolul ADMINISTRATOR. */
@Entity
@JsonRootName("administrator")
@DiscriminatorValue("ADMINISTRATOR")
public class Administrator extends Utilizator {

    @Override
    public Rol getRol() { return Rol.ADMINISTRATOR; }

}
