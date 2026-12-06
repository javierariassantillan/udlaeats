# UdlaEats – Implementación en OpenXava (Proyecto 6, P3-TA1)

Esqueleto funcional de **UdlaEats**, la plataforma de pedidos anticipados (pick-up), entregas en aula y encargos dentro del campus de la UDLA.
Las clases implementan el diagrama de clases UML y el diagrama entidad-relación del documento de arquitectura (Proyecto 5). OpenXava genera las pantallas de gestión a partir de ellas.

**Materia:** ISWZ3207 – Validación y Verificación de Software (UDLA)
**Docente:** Carlos Balladares
**Grupo 3:** Javier Arias, Alejandro Moreira, Juan Carlos Antamba, Kevin Maquis, Rodrigo Andrade, Andrew Vilcacundo

## Tecnologías
- OpenXava (Spring Boot, Jakarta Persistence, Hibernate, Lombok)
- MySQL 8.4 (base `udlaeatsdb`)
- Java 17 o superior, Maven

## Modelo implementado (`src/main/java/com/grupo3/udlaeats/model`)
| Grupo | Clases |
|---|---|
| Base | `Identificable` (clave primaria común) |
| Usuarios (herencia en una tabla, columna `rol`) | `Usuario` (abstracta), `Estudiante`, `Repartidor`, `Restaurante`, `Administrador` |
| Pedidos (herencia en una tabla, columna `tipo`) | `Pedido` (abstracta), `PedidoPickup`, `PedidoEntrega` |
| Catálogos | `Ubicacion`, `Producto` |
| Del pedido | `DetallePedido`, `HistorialEstado`, `MensajeChat`, `Calificacion`, `Incidencia` |
| Otros | `Notificacion`, `BitacoraAdmin` |
| Enumeraciones | `EstadoCuenta`, `EstadoPedido`, `FormaPago`, `Modalidad`, `TipoUbicacion`, `EstadoIncidencia` |

## Reglas del SRS validadas en el modelo
- RF-01 correo `@udla.edu.ec` · RF-05 un solo Administrador · RF-10 cantidad mínima 1
- RF-14 código de retiro generado y único · RF-18 descripción de hasta 300 caracteres
- RF-24 transiciones de estado permitidas (validadas al guardar) · RF-26 calificación de 1 a 5, una por pedido
- RF-30 una incidencia resuelta necesita observación · RNF-23 consentimiento de datos personales

## Cómo ejecutar
1. Crear la base de datos y el usuario en MySQL:
   ```sql
   CREATE DATABASE udlaeatsdb;
   CREATE USER 'udlaeats'@'localhost' IDENTIFIED BY 'Udla2026*';
   GRANT ALL PRIVILEGES ON udlaeatsdb.* TO 'udlaeats'@'localhost';
   ```
2. Revisar `src/main/resources/application.properties` (usuario, contraseña y URL de MySQL).
3. Ejecutar la clase del paquete `run` y abrir `http://localhost:8080/udlaeats` (usuario `admin`, contraseña `admin`).

Las tablas se crean solas a partir de las clases al arrancar la aplicación.
