# Plataforma Fondos BTG Pactual

API REST para la gestión de fondos de inversión: suscripción (apertura), cancelación, historial de transacciones y notificaciones por email o SMS según preferencia del cliente.

## Requisitos

- Java 17 o superior
- Maven 3.8+

## Ejecución

```bash
mvn spring-boot:run
```

La aplicación queda disponible en `http://localhost:8080`.

## Pruebas

```bash
mvn test
```

## Documentación y entrada

- **Página de entrada**: [http://localhost:8080/](http://localhost:8080/) — índice con enlaces a la documentación y listado de endpoints.
- **Swagger UI**: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html) — documentación interactiva OpenAPI 3.

## Endpoints principales

| Método | Path | Descripción |
|--------|------|-------------|
| GET | /api/fondos | Listar fondos disponibles |
| GET | /api/fondos/{id} | Obtener fondo por ID |
| POST | /api/suscripciones | Suscribirse a un fondo (apertura) |
| POST | /api/suscripciones/cancelar | Cancelar suscripción |
| GET | /api/clientes/{clienteId}/transacciones | Historial de transacciones del cliente |

## Datos iniciales

Los datos se cargan desde JSON en `src/main/resources/data/`:

- `fondos.json`: catálogo de fondos (montos mínimos y categorías).
- `clientes.json`: clientes con saldo inicial (por defecto 500.000 COP) y preferencia de notificación.
- `transacciones.json`: historial (se persiste en `./data/` si la propiedad `app.data.path` está configurada).

## Estructura del proyecto

- `controller/`: controladores REST.
- `service/`: interfaces e implementaciones de lógica de negocio.
- `repository/`: interfaces e implementaciones de acceso a datos (lectura/escritura JSON).
- `dto/`: objetos de request/response.
- `model/`: entidades de dominio.
- `exception/`: excepciones y manejo global (`@ControllerAdvice`).

## Base de datos BTG

Consultas SQL sobre la base de datos **BTG** (esquema independiente: cliente, producto, sucursal, inscripcion, disponibilidad, visitan):

- **Documentación y consulta:** [docs/sql/CONSULTAS_BTG.md](docs/sql/CONSULTAS_BTG.md) — enunciado, esquema y SQL para *clientes con algún producto inscrito disponible solo en sucursales que visitan*.
- **Script ejecutable:** [docs/sql/clientes_producto_solo_sucursales_visitan.sql](docs/sql/clientes_producto_solo_sucursales_visitan.sql).
