package com.grupo3.udlaeats.model;

import java.time.*;
import jakarta.persistence.*;
import jakarta.validation.*;
import org.openxava.jpa.*;

@Entity
@DiscriminatorValue("ADMINISTRADOR")
public class Administrador extends Usuario {

    /** RF-05: solo puede existir una cuenta de Administrador. */
    @PrePersist
    void validarUnicoAdministrador() {
        Long cantidad = XPersistence.getManager()
                .createQuery("select count(a) from Administrador a", Long.class)
                .setFlushMode(FlushModeType.COMMIT)
                .getSingleResult();
        if (cantidad > 0) {
            throw new ValidationException("Ya existe un Administrador: UdlaEats admite una sola cuenta con ese rol (RF-05)");
        }
    }

    /** RF-31 */
    public void habilitarCuenta(Usuario usuario) {
        usuario.estado = EstadoCuenta.ACTIVA;
    }

    /** RF-29 */
    public void suspender(Usuario usuario) {
        usuario.estado = EstadoCuenta.SUSPENDIDA;
    }

    public void reactivar(Usuario usuario) {
        usuario.estado = EstadoCuenta.ACTIVA;
    }

    /** RF-30 */
    public void resolverIncidencia(Incidencia incidencia, String observacion) {
        incidencia.resolver(observacion);
    }
}
