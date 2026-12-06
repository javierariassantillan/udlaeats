package com.grupo3.udlaeats.model;

import java.math.*;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import org.openxava.annotations.*;
import org.openxava.calculators.*;
import lombok.*;

@Entity @Getter @Setter
@Table(uniqueConstraints = @UniqueConstraint(name = "uk_detalle", columnNames = {"pedido_id", "producto_id"}))
public class DetallePedido extends Identificable {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    PedidoPickup pedido;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @DescriptionsList(descriptionProperties = "nombre")
    Producto producto;

    @Min(value = 1, message = "La cantidad mínima es 1")   // RF-10
    @DefaultValueCalculator(value = IntegerCalculator.class, properties = @PropertyValue(name = "value", value = "1"))
    int cantidad = 1;

    /** Precio del momento: si se deja vacío se copia del producto y ya no cambia si el menú cambia (RF-09). */
    @Money
    BigDecimal precioUnitario;

    @PrePersist @PreUpdate
    void copiarPrecio() {
        if (precioUnitario == null && producto != null) precioUnitario = producto.precio;
    }

    @Money
    @Depends("cantidad, precioUnitario")
    public BigDecimal getSubtotal() {
        if (precioUnitario == null) return BigDecimal.ZERO;
        return precioUnitario.multiply(new BigDecimal(cantidad));
    }
}
