# Parte 2: Consultas SQL — Base de datos BTG

Documentación de la consulta SQL solicitada para la base de datos **BTG**, correspondiente a la parte 2 de la prueba técnica.

## Enunciado

Obtener los nombres de los clientes que tienen inscrito algún producto disponible solo en las sucursales que visitan.

(Se considera que no todas las sucursales ofrecen los mismos productos.)

## Esquema de la base de datos BTG

| Tabla | Columnas | Descripción |
|-------|----------|-------------|
| **cliente** | `id` (PK), `nombre`, `apellidos`, `ciudad` | Datos del cliente |
| **producto** | `id` (PK), `nombre`, `tipo_producto` | Catálogo de productos |
| **sucursal** | `id` (PK), `nombre`, `ciudad` | Sucursales |
| **inscripcion** | `id_producto`, `id_cliente` (PK compuesta; FK a producto y cliente) | Clientes inscritos en productos |
| **disponibilidad** | `id_sucursal`, `id_producto` (PK compuesta; FK a sucursal y producto) | Productos disponibles por sucursal |
| **visitan** | `id_sucursal`, `id_cliente`, `fecha_visita` (PK compuesta; FK a sucursal y cliente) | Visitas de clientes a sucursales |

Relaciones: cliente ↔ producto (inscripcion), sucursal ↔ producto (disponibilidad), cliente ↔ sucursal (visitan).

## Interpretación de la consulta

Un cliente cumple si existe **al menos un producto** tal que:

1. El cliente está inscrito en ese producto (`inscripcion`).
2. Ese producto está disponible en al menos una sucursal (`disponibilidad`).
3. **Todas** las sucursales donde el producto está disponible son sucursales que el cliente ha visitado (`visitan`).

Es decir: no puede haber ninguna sucursal que ofrezca el producto y que el cliente no haya visitado.

## Consulta SQL

```sql
SELECT DISTINCT
    c.nombre
FROM
    cliente AS c
WHERE
    EXISTS (
        SELECT
            1
        FROM
            inscripcion AS i
        WHERE
            i.id_cliente = c.id
            AND EXISTS (
                SELECT
                    1
                FROM
                    disponibilidad AS d_exist
                WHERE
                    d_exist.id_producto = i.id_producto
            )
            AND NOT EXISTS (
                SELECT
                    1
                FROM
                    disponibilidad AS d_avail
                WHERE
                    d_avail.id_producto = i.id_producto
                    AND NOT EXISTS (
                        SELECT
                            1
                        FROM
                            visitan AS v_visited
                        WHERE
                            v_visited.id_cliente = c.id
                            AND v_visited.id_sucursal = d_avail.id_sucursal
                    )
            )
    );
```

- **Primer `EXISTS` (disponibilidad):** el producto inscrito está disponible en al menos una sucursal.
- **`NOT EXISTS` (d_avail / v_visited):** no existe ninguna sucursal que tenga el producto y que el cliente no haya visitado; el producto queda disponible solo en sucursales que el cliente visita.

Script ejecutable: [clientes_producto_solo_sucursales_visitan.sql](clientes_producto_solo_sucursales_visitan.sql).
