package com.grupo3.udlaeats.model;

import java.math.*;
import java.util.*;
import jakarta.persistence.*;
import org.openxava.annotations.*;
import lombok.*;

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
        if (codigoRetiro == null) {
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

    /** RF-14: el restaurante valida el código antes de entregar. */
    public boolean validarCodigo(String codigo) {
        return codigoRetiro != null && codigoRetiro.equalsIgnoreCase(codigo);
    }

    @Override
    protected boolean esPickup() {
        return true;
    }
}
