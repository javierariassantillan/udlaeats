package com.grupo3.udlaeats.logica;

import java.math.BigDecimal;
import com.grupo3.udlaeats.model.*;

/**
 * Ejecución manual del algoritmo, sin base de datos ni pantallas.
 * Clic derecho sobre esta clase → Run 'PruebaManualValidador.main()'.
 */
public class PruebaManualValidador {

    static Restaurante cafeteria, otroLocal;
    static Producto seco, jugo, empanada, sanduche;

    public static void main(String[] args) {
        prepararDatos();

        // E1: pedido correcto → 2 x 2.50 + 1 x 1.25 = 6.25
        PedidoPickup e1 = pedido(EstadoCuenta.ACTIVA);
        linea(e1, seco, 2, null);
        linea(e1, jugo, 1, null);
        mostrar("E1 Pedido correcto", e1);

        // E2: la cuenta del estudiante no está activa
        PedidoPickup e2 = pedido(EstadoCuenta.PENDIENTE_VERIFICACION);
        linea(e2, seco, 1, null);
        mostrar("E2 Cuenta no activa", e2);

        // E3: pedido sin productos
        mostrar("E3 Pedido vacío", pedido(EstadoCuenta.ACTIVA));

        // E4: producto agotado
        PedidoPickup e4 = pedido(EstadoCuenta.ACTIVA);
        linea(e4, empanada, 1, null);
        mostrar("E4 Producto agotado", e4);

        // E5: producto de otro restaurante
        PedidoPickup e5 = pedido(EstadoCuenta.ACTIVA);
        linea(e5, sanduche, 1, null);
        mostrar("E5 Producto de otro restaurante", e5);

        // E6: valores límite de la cantidad: 10 se acepta, 11 y 0 no
        PedidoPickup e6a = pedido(EstadoCuenta.ACTIVA);
        linea(e6a, jugo, 10, null);
        mostrar("E6a Cantidad 10 (límite válido)", e6a);
        PedidoPickup e6b = pedido(EstadoCuenta.ACTIVA);
        linea(e6b, jugo, 11, null);
        mostrar("E6b Cantidad 11 (fuera del límite)", e6b);
        PedidoPickup e6c = pedido(EstadoCuenta.ACTIVA);
        linea(e6c, jugo, 0, null);
        mostrar("E6c Cantidad 0 (fuera del límite)", e6c);

        // E7: más de 20 unidades en total (10 + 10 + 1 = 21)
        PedidoPickup e7 = pedido(EstadoCuenta.ACTIVA);
        linea(e7, seco, 10, null);
        linea(e7, jugo, 10, null);
        linea(e7, cafeteriaExtra(), 1, null);
        mostrar("E7 Más de 20 unidades", e7);

        // E8: el precio del producto cambió, pero la línea guardó el precio anterior
        PedidoPickup e8 = pedido(EstadoCuenta.ACTIVA);
        linea(e8, seco, 2, new BigDecimal("2.00"));
        mostrar("E8 Usa el precio guardado en la línea", e8);
    }

    static void prepararDatos() {
        cafeteria = new Restaurante();
        cafeteria.setNombreLocal("Cafetería Granados");
        otroLocal = new Restaurante();
        otroLocal.setNombreLocal("Food Truck UDLA Park");
        seco = producto(cafeteria, "Seco de pollo", "2.50", false);
        jugo = producto(cafeteria, "Jugo natural", "1.25", false);
        empanada = producto(cafeteria, "Empanada de viento", "0.90", true);
        sanduche = producto(otroLocal, "Sánduche de pernil", "3.00", false);
    }

    static Producto cafeteriaExtra() {
        return producto(cafeteria, "Agua sin gas", "0.60", false);
    }

    static Producto producto(Restaurante r, String nombre, String precio, boolean agotado) {
        Producto p = new Producto();
        p.setRestaurante(r);
        p.setNombre(nombre);
        p.setPrecio(new BigDecimal(precio));
        p.setAgotado(agotado);
        return p;
    }

    static PedidoPickup pedido(EstadoCuenta estadoCuenta) {
        Estudiante ana = new Estudiante();
        ana.setNombre("Ana Pérez");
        ana.setEstado(estadoCuenta);
        PedidoPickup p = new PedidoPickup();
        p.setSolicitante(ana);
        p.setRestaurante(cafeteria);
        return p;
    }

    static void linea(PedidoPickup pedido, Producto producto, int cantidad, BigDecimal precioGuardado) {
        DetallePedido d = new DetallePedido();
        d.setPedido(pedido);
        d.setProducto(producto);
        d.setCantidad(cantidad);
        d.setPrecioUnitario(precioGuardado);
        pedido.getDetalles().add(d);
    }

    static void mostrar(String escenario, PedidoPickup pedido) {
        ResultadoValidacion r = ValidadorPedido.validar(pedido);
        System.out.println(escenario);
        System.out.println("   Válido: " + (r.esValido() ? "SÍ" : "NO") + "   Unidades: " + r.getUnidades() + "   Total: $" + r.getTotal());
        for (String e : r.getErrores()) System.out.println("   - " + e);
        System.out.println();
    }
}
