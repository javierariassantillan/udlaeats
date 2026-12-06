package com.grupo3.udlaeats.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import org.openxava.annotations.*;
import lombok.*;

@Entity @Getter @Setter
@DiscriminatorValue("ENTREGA")
public class PedidoEntrega extends Pedido {

    @Enumerated(EnumType.STRING) @Column(length = 15) @Required
    Modalidad modalidad;

    @Column(length = 300) @Required
    @Size(max = 300, message = "La descripción admite máximo 300 caracteres")   // RF-18
    @TextArea
    String descripcion;

    @ManyToOne(fetch = FetchType.LAZY)
    @DescriptionsList(descriptionProperties = "bloque, nombre")
    @Required
    Ubicacion puntoRecogida;   // RF-16, RF-17: solo puntos del catálogo

    @ManyToOne(fetch = FetchType.LAZY)
    @DescriptionsList(descriptionProperties = "bloque, nombre")
    @Required
    Ubicacion puntoEntrega;

    @ManyToOne(fetch = FetchType.LAZY)
    @DescriptionsList(descriptionProperties = "nombre")
    Repartidor repartidor;   // 0..1 (RF-22)

    /** RF-22: solo se asigna si el pedido sigue Pendiente y sin repartidor. */
    public void asignarRepartidor(Repartidor nuevo) {
        if (repartidor != null || estado != EstadoPedido.PENDIENTE) {
            throw new IllegalStateException("Pedido ya asignado");
        }
        repartidor = nuevo;
    }

    @Override
    protected boolean esPickup() {
        return false;
    }
}
