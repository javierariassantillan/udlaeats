package com.grupo3.udlaeats.model;

import jakarta.persistence.*;

@Entity
@DiscriminatorValue("REPARTIDOR")
public class Repartidor extends Usuario {

    /** RF-22: toma un pedido de entrega que sigue Pendiente y sin repartidor. */
    public HistorialEstado tomarPedido(PedidoEntrega pedido) {
        pedido.asignarRepartidor(this);
        return pedido.cambiarEstado(EstadoPedido.EN_PROCESO, this);
    }

    /** RF-24: marca la entrega. */
    public HistorialEstado marcarEntregado(PedidoEntrega pedido) {
        return pedido.cambiarEstado(EstadoPedido.ENTREGADO, this);
    }

    @Override
    protected boolean requiereHabilitacion() {
        return true;
    }
}
