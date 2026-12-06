package com.grupo3.udlaeats.model;

import java.time.*;
import java.util.*;
import jakarta.persistence.*;
import jakarta.validation.*;
import org.openxava.annotations.*;
import org.openxava.calculators.*;
import lombok.*;

/**
 * Clase abstracta con el estado y la máquina de estados del pedido (RF-12, RF-24).
 * Herencia en una sola tabla "pedido" con la columna "tipo", como en el diagrama ER.
 */
@Entity @Getter @Setter
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "tipo", length = 20)
public abstract class Pedido extends Identificable {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @DescriptionsList(descriptionProperties = "nombre")
    Estudiante solicitante;

    @Enumerated(EnumType.STRING) @Column(length = 20)
    @DefaultValueCalculator(value = EnumCalculator.class, properties = {
        @PropertyValue(name = "enumType", value = "com.grupo3.udlaeats.model.EstadoPedido"),
        @PropertyValue(name = "value", value = "PENDIENTE") })
    EstadoPedido estado = EstadoPedido.PENDIENTE;

    @Enumerated(EnumType.STRING) @Column(length = 15) @Required
    FormaPago formaPago;   // RF-20: el pago se hace fuera del sistema

    @ReadOnly
    LocalDateTime fechaCreacion;

    @OneToMany(mappedBy = "pedido", cascade = CascadeType.REMOVE)
    @ListProperties("fechaHora, estadoAnterior, estadoNuevo, usuario.nombre")
    @ReadOnly
    Collection<HistorialEstado> historial = new ArrayList<>();

    @OneToMany(mappedBy = "pedido", cascade = CascadeType.REMOVE)
    @ListProperties("fechaHora, autor.nombre, contenido")
    Collection<MensajeChat> mensajes = new ArrayList<>();

    /** Estado con el que se cargó el pedido, para validar la transición al guardar. */
    @Transient @Hidden
    EstadoPedido estadoCargado;

    @PostLoad
    void recordarEstado() {
        estadoCargado = estado;
    }

    @PrePersist
    void alCrear() {
        if (fechaCreacion == null) fechaCreacion = LocalDateTime.now();
        if (estado == null) estado = EstadoPedido.PENDIENTE;
        if (estado != EstadoPedido.PENDIENTE) {
            throw new ValidationException("Todo pedido nuevo empieza en estado PENDIENTE");
        }
    }

    /** RF-24: rechaza cualquier transición que no esté en la Tabla 6 del documento de arquitectura. */
    @PreUpdate
    void validarTransicion() {
        if (estadoCargado != null && estadoCargado != estado && !puedeTransicionar(estadoCargado, estado)) {
            throw new ValidationException("Transición no permitida: " + estadoCargado + " → " + estado);
        }
    }

    public boolean puedeTransicionar(EstadoPedido nuevo) {
        return puedeTransicionar(estado, nuevo);
    }

    boolean puedeTransicionar(EstadoPedido actual, EstadoPedido nuevo) {
        switch (actual) {
            case PENDIENTE:
                return nuevo == EstadoPedido.EN_PROCESO || nuevo == EstadoPedido.CANCELADO;
            case EN_PROCESO:
                return nuevo == EstadoPedido.CANCELADO
                    || (esPickup() && nuevo == EstadoPedido.LISTO_PARA_RETIRAR)
                    || (!esPickup() && nuevo == EstadoPedido.ENTREGADO);
            case LISTO_PARA_RETIRAR:
                return esPickup() && nuevo == EstadoPedido.ENTREGADO;
            default:
                return false;   // ENTREGADO y CANCELADO son estados finales
        }
    }

    /** Cambia el estado y devuelve el registro de historial (RF-25). */
    public HistorialEstado cambiarEstado(EstadoPedido nuevo, Usuario usuario) {
        if (!puedeTransicionar(nuevo)) {
            throw new IllegalStateException("Transición no permitida: " + estado + " → " + nuevo);
        }
        HistorialEstado h = new HistorialEstado();
        h.pedido = this;
        h.usuario = usuario;
        h.estadoAnterior = estado;
        h.estadoNuevo = nuevo;
        h.fechaHora = LocalDateTime.now();
        estado = nuevo;
        historial.add(h);
        return h;
    }

    public HistorialEstado cancelar(Usuario usuario) {
        return cambiarEstado(EstadoPedido.CANCELADO, usuario);
    }

    protected abstract boolean esPickup();
}
