package com.grupo3.udlaeats.model;

import java.time.*;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import org.openxava.annotations.*;
import lombok.*;

/** Una sola calificación por pedido, de 1 a 5 estrellas (RF-26). */
@Entity @Getter @Setter
public class Calificacion extends Identificable {

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(unique = true)
    @DescriptionsList(descriptionProperties = "id, estado")
    Pedido pedido;

    @Min(value = 1, message = "Mínimo 1 estrella") @Max(value = 5, message = "Máximo 5 estrellas")
    int estrellas;

    @Column(length = 300)
    String comentario;

    @ReadOnly
    LocalDateTime fecha;

    @PrePersist
    void alCalificar() {
        if (fecha == null) fecha = LocalDateTime.now();
    }
}
