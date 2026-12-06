package com.grupo3.udlaeats.model;

import java.time.*;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import org.openxava.annotations.*;
import org.openxava.calculators.*;
import lombok.*;

/**
 * Clase abstracta con los datos de cuenta que comparten los cuatro roles (RF-01 a RF-04).
 * Herencia en una sola tabla: la columna "rol" indica el tipo de usuario.
 */
@Entity @Getter @Setter
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "rol", length = 20)
public abstract class Usuario extends Identificable {

    @Column(length = 100) @Required
    String nombre;

    @Column(length = 120, unique = true) @Required
    @Pattern(regexp = "^[A-Za-z0-9._%+-]+@udla\\.edu\\.ec$",
             message = "El correo debe ser institucional (@udla.edu.ec)")   // RF-01
    String correo;

    @Column(length = 100) @Required
    @Stereotype("PASSWORD")
    String hashContrasena;

    @Enumerated(EnumType.STRING) @Column(length = 25)
    @DefaultValueCalculator(value = EnumCalculator.class, properties = {
        @PropertyValue(name = "enumType", value = "com.grupo3.udlaeats.model.EstadoCuenta"),
        @PropertyValue(name = "value", value = "PENDIENTE_VERIFICACION") })
    EstadoCuenta estado = EstadoCuenta.PENDIENTE_VERIFICACION;

    @ReadOnly
    int intentosFallidos;

    @ReadOnly
    LocalDateTime bloqueadoHasta;

    @AssertTrue(message = "Debe aceptar el tratamiento de datos personales (LOPDP)")   // RNF-23
    boolean consentimientoDatos;

    @ReadOnly
    LocalDateTime fechaRegistro;

    @PrePersist
    void alRegistrar() {
        if (fechaRegistro == null) fechaRegistro = LocalDateTime.now();
        if (estado == null) estado = EstadoCuenta.PENDIENTE_VERIFICACION;
    }

    /** RF-02: al confirmar el enlace, la cuenta pasa a activa (o a espera de habilitación). */
    public void verificarCorreo() {
        estado = requiereHabilitacion() ? EstadoCuenta.PENDIENTE_HABILITACION : EstadoCuenta.ACTIVA;
    }

    /** RNF-08: bloqueo de 15 minutos tras 5 intentos fallidos. */
    public void registrarIntentoFallido() {
        intentosFallidos++;
        if (intentosFallidos >= 5) {
            bloqueadoHasta = LocalDateTime.now().plusMinutes(15);
            intentosFallidos = 0;
        }
    }

    public boolean estaBloqueado() {
        return bloqueadoHasta != null && bloqueadoHasta.isAfter(LocalDateTime.now());
    }

    /** Repartidores y restaurantes necesitan habilitación del Administrador (RF-31). */
    protected boolean requiereHabilitacion() {
        return false;
    }
}
