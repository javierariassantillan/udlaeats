package com.grupo3.udlaeats.model;

import java.util.*;
import jakarta.persistence.*;
import org.openxava.annotations.*;
import lombok.*;

@Entity @Getter @Setter
@DiscriminatorValue("RESTAURANTE")
public class Restaurante extends Usuario {

    @Column(length = 80)
    String nombreLocal;

    @ManyToOne(fetch = FetchType.LAZY)
    @DescriptionsList(descriptionProperties = "bloque, nombre")
    Ubicacion ubicacion;

    @OneToMany(mappedBy = "restaurante", cascade = CascadeType.REMOVE)
    @ListProperties("nombre, precio, agotado")
    Collection<Producto> productos = new ArrayList<>();

    /** RF-09 */
    public void agregarProducto(Producto producto) {
        producto.restaurante = this;
        productos.add(producto);
    }

    /** RF-08 */
    public void marcarAgotado(Producto producto) {
        producto.agotado = true;
    }

    /** RF-12: Pendiente → En proceso → Listo para retirar. */
    public HistorialEstado avanzarEstado(PedidoPickup pedido) {
        EstadoPedido siguiente = pedido.estado == EstadoPedido.PENDIENTE
                ? EstadoPedido.EN_PROCESO : EstadoPedido.LISTO_PARA_RETIRAR;
        return pedido.cambiarEstado(siguiente, this);
    }

    @Override
    protected boolean requiereHabilitacion() {
        return true;
    }
}
