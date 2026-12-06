package com.grupo3.udlaeats.model;

import jakarta.persistence.*;
import org.openxava.annotations.*;
import org.openxava.calculators.*;
import lombok.*;

/** Catálogo de puntos del campus (RF-16, RF-17). */
@Entity @Getter @Setter
@Table(uniqueConstraints = @UniqueConstraint(name = "uk_ubicacion", columnNames = {"bloque", "nombre"}))
public class Ubicacion extends Identificable {

    @Column(length = 20) @Required
    String bloque;

    @Column(length = 80) @Required
    String nombre;

    @Enumerated(EnumType.STRING) @Column(length = 20) @Required
    TipoUbicacion tipo;

    @DefaultValueCalculator(TrueCalculator.class)
    boolean activa = true;
}
