package com.grupo3.udlaeats.model;

import jakarta.persistence.*;
import org.openxava.annotations.*;
import lombok.*;

/** Clave primaria común a todas las entidades (BIGINT autoincremental, como en el diagrama ER). */
@MappedSuperclass @Getter @Setter
public class Identificable {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Hidden
    Long id;
}
