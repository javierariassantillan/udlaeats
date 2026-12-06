package com.grupo3.udlaeats.model;

import jakarta.persistence.*;

@Entity
@DiscriminatorValue("ESTUDIANTE")
public class Estudiante extends Usuario {

    /** RF-10: crea un pedido pick-up en estado Pendiente. */
    public PedidoPickup crearPedidoPickup(Restaurante restaurante, FormaPago formaPago) {
        PedidoPickup p = new PedidoPickup();
        p.solicitante = this;
        p.restaurante = restaurante;
        p.formaPago = formaPago;
        return p;
    }

    /** RF-16 a RF-18: solicita una entrega en aula o un encargo. */
    public PedidoEntrega solicitarEntrega(Modalidad modalidad, Ubicacion recogida, Ubicacion entrega,
                                          String descripcion, FormaPago formaPago) {
        PedidoEntrega p = new PedidoEntrega();
        p.solicitante = this;
        p.modalidad = modalidad;
        p.puntoRecogida = recogida;
        p.puntoEntrega = entrega;
        p.descripcion = descripcion;
        p.formaPago = formaPago;
        return p;
    }

    /** RF-15: el solicitante solo puede cancelar mientras el pedido está Pendiente. */
    public void cancelarPedido(Pedido pedido) {
        if (pedido.estado != EstadoPedido.PENDIENTE) {
            throw new IllegalStateException("Solo se puede cancelar un pedido Pendiente");
        }
        pedido.cambiarEstado(EstadoPedido.CANCELADO, this);
    }

    /** RF-26: calificación de 1 a 5 de un pedido entregado. */
    public Calificacion calificar(Pedido pedido, int estrellas, String comentario) {
        Calificacion c = new Calificacion();
        c.pedido = pedido;
        c.estrellas = estrellas;
        c.comentario = comentario;
        return c;
    }
}
