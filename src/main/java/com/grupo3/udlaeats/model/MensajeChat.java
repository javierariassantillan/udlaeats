package com.grupo3.udlaeats.model;

import java.time.*;
import jakarta.persistence.*;
import org.openxava.annotations.*;
import lombok.*;

/** Chat entre el solicitante y quien atiende el pedido (RF-23). */
@Entity @Getter @Setter
public class MensajeChat extends Identificable {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @DescriptionsList(descriptionProperties = "id, estado")
    Pedido pedido;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @DescriptionsList(descriptionProperties = "nombre")
    Usuario autor;

    @Column(length = 500) @Required
    String contenido;

    @ReadOnly
    LocalDateTime fechaHora;

    @PrePersist
    void alEnviar() {
        if (fechaHora == null) fechaHora = LocalDateTime.now();
    }
}
