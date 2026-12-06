package com.grupo3.udlaeats.model;

import java.math.*;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import org.openxava.annotations.*;
import lombok.*;

@Entity @Getter @Setter
public class Producto extends Identificable {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @DescriptionsList(descriptionProperties = "nombreLocal")
    Restaurante restaurante;

    @Column(length = 80) @Required
    String nombre;

    @Column(length = 255)
    String descripcion;

    @Money @Required
    @DecimalMin(value = "0.01", message = "El precio debe ser mayor que 0")
    BigDecimal precio;

    boolean agotado;   // RF-08

    public void actualizarPrecio(BigDecimal nuevoPrecio) {
        precio = nuevoPrecio;
    }
}
