-- SOLO CONSULTAS: pueden repetirse después de registrar nuevos datos en el sistema.
-- En DB Browser, ejecuta una consulta a la vez para ver cada resultado.
SELECT 'Clientes' AS tabla, COUNT(*) AS cantidad FROM clientes
UNION ALL SELECT 'Destinos', COUNT(*) FROM destinos
UNION ALL SELECT 'Tipos de mercancía', COUNT(*) FROM tipos_mercancia
UNION ALL SELECT 'Envíos', COUNT(*) FROM envios
UNION ALL SELECT 'Historial', COUNT(*) FROM historial_estados
UNION ALL SELECT 'Usuarios', COUNT(*) FROM usuarios;

-- No se muestran la sal ni el hash de la contraseña.
SELECT u.id,u.usuario,u.nombre,u.rol,u.cliente_id,c.nombre AS cliente_vinculado,u.activo,u.ultimo_acceso
FROM usuarios u LEFT JOIN clientes c ON c.id=u.cliente_id ORDER BY u.id;

-- Debe devolver solo las tres guías asociadas al cliente de demostración.
SELECT guia,estado FROM envios
WHERE remitente_id=1 OR destinatario_id=1 ORDER BY id;

SELECT e.guia,r.nombre AS remitente,d.nombre AS destinatario,c.ciudad AS destino,
       t.nombre AS mercancia,e.unidades,e.peso_gramos/1000.0 AS peso_total_kg,
       e.unidades*30 AS kg_incluidos,
       MAX(0,e.peso_gramos/1000.0-e.unidades*30) AS kg_adicionales,e.estado,
       e.flete_centavos/100.0 AS flete_COP,e.seguro_centavos/100.0 AS seguro_COP,
       e.total_centavos/100.0 AS total_COP
FROM envios e JOIN clientes r ON r.id=e.remitente_id
JOIN clientes d ON d.id=e.destinatario_id
JOIN destinos c ON c.id=e.destino_id
JOIN tipos_mercancia t ON t.id=e.tipo_mercancia_id
ORDER BY e.id;

-- Se actualiza cuando guardas otro cliente desde la aplicación.
SELECT id,documento,nombre,telefono,direccion FROM clientes ORDER BY id DESC;

-- Se actualiza cuando guardas otro envío desde la aplicación.
SELECT id,guia,fecha_registro,unidades,estado,total_centavos/100.0 AS total_COP
FROM envios ORDER BY id DESC LIMIT 5;

SELECT estado,COUNT(*) AS cantidad FROM envios GROUP BY estado;

SELECT e.guia,h.fecha,h.estado,h.observacion
FROM historial_estados h JOIN envios e ON e.id=h.envio_id
WHERE e.guia='ENV-000001' ORDER BY h.id;

PRAGMA integrity_check;
PRAGMA foreign_key_check;
