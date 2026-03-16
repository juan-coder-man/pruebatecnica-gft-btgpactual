-- Clientes con al menos un producto inscrito disponible solo en sucursales que visitan.
-- Base de datos: BTG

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
