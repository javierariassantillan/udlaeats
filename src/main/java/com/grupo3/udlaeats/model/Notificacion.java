package com.grupo3.udlaeats.model;

import java.time.*;
import jakarta.persistence.*;
import org.openxava.annotations.*;
import lombok.*;

/** Aviso de cambio de estado para un usuario (RF-13). */
@Entity @Getter @Setter
public class Notificacion extends Identificable {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @DescriptionsList(descriptionProperties = "nombre")
    Usuario usuario;

    @ManyToOne(fetch = FetchType.LAZY)
    @DescriptionsList(descriptionProperties = "id, estado")
    Pedido pedido;

    @Column(length = 200) @Required
    String mensaje;

    boolean leida;

    @ReadOnly
    LocalDateTime fecha;

    @PrePersist
    void alCrear() {
        if (fecha == null) fecha = LocalDateTime.now();
    }

    public void marcarLeida() {
        leida = true;
    }
}
