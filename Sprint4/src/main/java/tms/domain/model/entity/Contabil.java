package tms.domain.model.entity;

import com.fasterxml.jackson.annotation.*;

import jakarta.persistence.*;
import tms.domain.model.enums.Rol;

/** Utilizator cu rolul CONTABIL. */
@Entity
@JsonRootName("contabil")
@DiscriminatorValue("CONTABIL")
public class Contabil extends Utilizator {

    @Override
    public Rol getRol() { return Rol.CONTABIL; }

}
