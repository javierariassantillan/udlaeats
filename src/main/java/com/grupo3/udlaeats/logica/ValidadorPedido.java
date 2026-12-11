package com.grupo3.udlaeats.logica;

import java.math.BigDecimal;
import java.util.*;
import com.grupo3.udlaeats.model.*;

/**
 * Algoritmo de revisión de un pedido pick-up (Proyecto 8).
 *
 * Revisa que el pedido se pueda aceptar y calcula su total:
 *  - la cuenta del estudiante debe estar ACTIVA (hallazgo H3 del Proyecto 6);
 *  - el pedido debe tener al menos un producto;
 *  - cada producto debe estar disponible y ser del mismo restaurante;
 *  - la cantidad de cada línea va de 1 a MAX_POR_PRODUCTO (RF-10);
 *  - el total se calcula con el precio guardado en la línea y, si no hay, con el del producto;
 *  - el pedido completo no puede pasar de MAX_UNIDADES.
 */
public class ValidadorPedido {

    public static final int MAX_POR_PRODUCTO = 10;
    public static final int MAX_UNIDADES = 20;

    public static ResultadoValidacion validar(PedidoPickup pedido) {
        List<String> errores = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;
        int unidades = 0;

        // D1: la cuenta del estudiante debe estar activa
        Estudiante estudiante = pedido.getSolicitante();
        if (estudiante == null || estudiante.getEstado() != EstadoCuenta.ACTIVA) {
            errores.add("La cuenta del estudiante debe estar ACTIVA para hacer pedidos");
        }

        // D2: el pedido necesita al menos un producto
        if (pedido.getDetalles().isEmpty()) {
            errores.add("El pedido debe tener al menos un producto");
            return new ResultadoValidacion(errores, total, unidades);
        }

        // D3: se recorre cada línea del pedido
        for (DetallePedido linea : pedido.getDetalles()) {
            Producto producto = linea.getProducto();

            // D4: línea sin producto
            if (producto == null) {
                errores.add("Hay una línea sin producto");
                continue;
            }
            // D5: producto agotado (RF-08)
            if (producto.isAgotado()) {
                errores.add("Producto agotado: " + producto.getNombre());
            }
            // D6: el producto tiene que ser del mismo restaurante del pedido
            if (producto.getRestaurante() != pedido.getRestaurante()) {
                errores.add("Producto de otro restaurante: " + producto.getNombre());
            }
            // D7: cantidad entre 1 y MAX_POR_PRODUCTO (RF-10)
            if (linea.getCantidad() < 1 || linea.getCantidad() > MAX_POR_PRODUCTO) {
                errores.add("La cantidad de " + producto.getNombre() + " debe estar entre 1 y " + MAX_POR_PRODUCTO);
            } else {
                // D8: se usa el precio guardado en la línea; si no hay, el del producto (RF-09)
                BigDecimal precio = linea.getPrecioUnitario() != null ? linea.getPrecioUnitario() : producto.getPrecio();
                total = total.add(precio.multiply(BigDecimal.valueOf(linea.getCantidad())));
                unidades += linea.getCantidad();
            }
        }

        // D9: límite de unidades por pedido
        if (unidades > MAX_UNIDADES) {
            errores.add("Un pedido admite máximo " + MAX_UNIDADES + " unidades");
        }
        return new ResultadoValidacion(errores, total, unidades);
    }
}
