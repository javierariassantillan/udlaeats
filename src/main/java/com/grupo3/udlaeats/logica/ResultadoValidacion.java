package com.grupo3.udlaeats.logica;

import java.math.BigDecimal;
import java.util.*;

/**
 * Resultado de revisar un pedido pick-up antes de que el restaurante lo acepte.
 * Guarda la lista de errores encontrados, el total y el número de unidades.
 */
public class ResultadoValidacion {

    private final List<String> errores;
    private final BigDecimal total;
    private final int unidades;

    public ResultadoValidacion(List<String> errores, BigDecimal total, int unidades) {
        this.errores = errores;
        this.total = total;
        this.unidades = unidades;
    }

    public boolean esValido() {
        return errores.isEmpty();
    }

    public List<String> getErrores() {
        return errores;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public int getUnidades() {
        return unidades;
    }

    @Override
    public String toString() {
        if (esValido()) {
            return "Listo para aceptar · " + unidades + " unidades · total $" + total;
        }
        return String.join(" | ", errores);
    }
}
