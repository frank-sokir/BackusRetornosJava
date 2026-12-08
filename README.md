# Sistema de Gestión de Retornos y Stock Crítico – Backus (Java · MVC + DAO + Capas · MySQL)

## Requisitos
- JDK 17 o superior
- MySQL 8 (XAMPP, WAMP o MySQL Server)
- IDE: IntelliJ IDEA, NetBeans, Eclipse o VS Code con "Extension Pack for Java" (Maven viene integrado)

## Cómo ejecutarlo
1. Enciende MySQL.
2. Abre la carpeta `BackusRetornosJava` en el IDE como proyecto Maven (espera a que descargue las dependencias).
3. Revisa `src/main/resources/application.properties`: por defecto usa `root` sin clave (XAMPP). Si tu MySQL tiene clave, cámbiala ahí o define las variables `DB_USER` y `DB_PASSWORD`.
4. Ejecuta la clase `BackusRetornosApplication` (o en terminal: `mvn spring-boot:run`).
5. La base `backus_retornos`, sus 11 tablas y los datos iniciales se crean solos.
6. Abre http://localhost:8080

Usuarios demo (clave `123456`, guardada como hash SHA-256):
`admin` (Administrador) · `gperez` (Supervisor) · `recep01` (Recepcionista) · `oper01` (Operario)

## Estructura por capas
| Capa | Paquete / carpeta |
|---|---|
| Presentación (Vista) | `src/main/resources/templates`, `static/css` |
| Controlador (MVC) | `controller` |
| Aplicación | `service` (transacciones ACID) |
| Dominio (Modelo) | `model` (reglas: semáforo, umbrales, validaciones) |
| Acceso a Datos (DAO) | `dao` (interfaces + implementaciones JDBC) |
| Infraestructura | `application.properties`, `schema.sql`, pool HikariCP |

## Pruebas
`mvn test` ejecuta `ReglasNegocioTest` (JUnit 5).
