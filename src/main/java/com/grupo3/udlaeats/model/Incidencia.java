package com.grupo3.udlaeats.model;

import java.time.*;
import jakarta.persistence.*;
import jakarta.validation.*;
import org.openxava.annotations.*;
import org.openxava.calculators.*;
import lombok.*;

/** Reporte de un problema en un pedido (RF-27) y su resolución por el Administrador (RF-30). */
@Entity @Getter @Setter
public class Incidencia extends Identificable {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @DescriptionsList(descriptionProperties = "id, estado")
    Pedido pedido;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @DescriptionsList(descriptionProperties = "nombre")
    Usuario reportadoPor;

    @Column(length = 500) @Required @TextArea
    String descripcion;

    @Enumerated(EnumType.STRING) @Column(length = 10)
    @DefaultValueCalculator(value = EnumCalculator.class, properties = {
        @PropertyValue(name = "enumType", value = "com.grupo3.udlaeats.model.EstadoIncidencia"),
        @PropertyValue(name = "value", value = "ABIERTA") })
    EstadoIncidencia estado = EstadoIncidencia.ABIERTA;

    @Column(length = 300)
    String observacion;

    @ReadOnly
    LocalDateTime fechaReporte;

    @ReadOnly
    LocalDateTime fechaResolucion;

    @PrePersist @PreUpdate
    void validarResolucion() {
        if (fechaReporte == null) fechaReporte = LocalDateTime.now();
        if (estado == null) estado = EstadoIncidencia.ABIERTA;
        if (estado == EstadoIncidencia.RESUELTA) {
            if (observacion == null || observacion.isBlank()) {
                throw new ValidationException("Para resolver una incidencia hay que escribir una observación (RF-30)");
            }
            if (fechaResolucion == null) fechaResolucion = LocalDateTime.now();
        }
    }

    public void resolver(String obs) {
        observacion = obs;
        estado = EstadoIncidencia.RESUELTA;
        fechaResolucion = LocalDateTime.now();
    }
}
