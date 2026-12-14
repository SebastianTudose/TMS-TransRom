package tms.domain.model.entity;

import com.fasterxml.jackson.annotation.*;

import jakarta.persistence.*;
import tms.domain.model.enums.Rol;

/** Utilizator cu rolul DISPECER. */
@Entity
@JsonRootName("dispecer")
@DiscriminatorValue("DISPECER")
public class Dispecer extends Utilizator {

    @Override
    public Rol getRol() { return Rol.DISPECER; }

}
