package com.grupo3.udlaeats.model;

import java.time.*;
import jakarta.persistence.*;
import org.openxava.annotations.*;
import lombok.*;

/** Trazabilidad de cada cambio de estado: fecha, hora y usuario (RF-25). */
@Entity @Getter @Setter
public class HistorialEstado extends Identificable {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @DescriptionsList(descriptionProperties = "id, estado")
    Pedido pedido;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @DescriptionsList(descriptionProperties = "nombre")
    Usuario usuario;

    @Enumerated(EnumType.STRING) @Column(length = 20)
    EstadoPedido estadoAnterior;

    @Enumerated(EnumType.STRING) @Column(length = 20) @Required
    EstadoPedido estadoNuevo;

    @ReadOnly
    LocalDateTime fechaHora;

    @PrePersist
    void alRegistrar() {
        if (fechaHora == null) fechaHora = LocalDateTime.now();
    }
}
