package com.grupo3.udlaeats.model;

import java.math.*;
import java.util.*;
import jakarta.persistence.*;
import org.openxava.annotations.*;
import lombok.*;
import com.grupo3.udlaeats.logica.*;

@Entity @Getter @Setter
@DiscriminatorValue("PICKUP")
public class PedidoPickup extends Pedido {

    @ManyToOne(fetch = FetchType.LAZY)
    @DescriptionsList(descriptionProperties = "nombreLocal")
    @Required
    Restaurante restaurante;

    @Column(length = 8, unique = true)
    @ReadOnly
    String codigoRetiro;   // RF-14

    @OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL)
    @ListProperties("producto.nombre, cantidad, precioUnitario, subtotal")
    Collection<DetallePedido> detalles = new ArrayList<>();

    @PrePersist
    void generarCodigoRetiro() {
        // Corrección del hallazgo H1: OpenXava manda el campo vacío ("") y no null
        if (codigoRetiro == null || codigoRetiro.isBlank()) {
            String letras = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
            StringBuilder sb = new StringBuilder();
            Random r = new Random();
            for (int i = 0; i < 6; i++) sb.append(letras.charAt(r.nextInt(letras.length())));
            codigoRetiro = sb.toString();
        }
    }

    /** Total calculado a partir de los detalles (RF-10). */
    @Money
    @Depends("detalles.subtotal")
    public BigDecimal getTotal() {
        BigDecimal total = BigDecimal.ZERO;
        for (DetallePedido d : detalles) total = total.add(d.getSubtotal());
        return total;
    }

    /** Proyecto 8: muestra en la pantalla el resultado del algoritmo de revisión del pedido. */
    @Depends("detalles.subtotal")
    public String getRevision() {
        return ValidadorPedido.validar(this).toString();
    }

    /** RF-14: el restaurante valida el código antes de entregar. */
    public boolean validarCodigo(String codigo) {
        return codigoRetiro != null && codigoRetiro.equalsIgnoreCase(codigo);
    }

    @Override
    protected boolean esPickup() {
        return true;
    }
}
