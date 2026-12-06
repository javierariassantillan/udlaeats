package com.grupo3.udlaeats.model;

import java.time.*;
import jakarta.persistence.*;
import org.openxava.annotations.*;
import lombok.*;

/** Registro de las acciones del Administrador (RNF-09). */
@Entity @Getter @Setter
public class BitacoraAdmin extends Identificable {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @DescriptionsList(descriptionProperties = "nombre")
    Administrador admin;

    @Column(length = 40) @Required
    String accion;

    @Column(length = 40) @Required
    String entidad;

    Long entidadId;

    @Column(length = 300)
    String detalle;

    @ReadOnly
    LocalDateTime fechaHora;

    @PrePersist
    void alRegistrar() {
        if (fechaHora == null) fechaHora = LocalDateTime.now();
    }
}
