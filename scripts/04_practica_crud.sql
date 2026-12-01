-- PRÁCTICA EN UNA COPIA DE LA BASE. Requiere scripts 01 y 02.
-- Ejecuta por bloques para observar los resultados. Al ejecutar todo el
-- archivo, el ROLLBACK final deja la base tal como estaba.
-- Guarda los cambios pendientes del editor antes de comenzar.
PRAGMA foreign_keys = ON;
BEGIN TRANSACTION;

-- C  CREATE: inserta 2 unidades a Bogotá, frágil, con 65 kg de peso total.
-- Las dos bases cubren 60 kg; solo 5 kg pagan kilo adicional.
-- Importes expresados en centavos de COP.
INSERT INTO envios
 (guia,fecha_registro,remitente_id,destinatario_id,destino_id,tipo_mercancia_id,
  unidades,peso_gramos,valor_declarado_centavos,direccion_entrega,estado,
  flete_centavos,seguro_centavos,total_centavos,observaciones)
VALUES
 ('PRUEBA-CRUD',strftime('%Y-%m-%dT%H:%M:%S','now','-5 hours'),1,2,3,2,
  2,65000,35000000,'Carrera 15 # 20-30','REGISTRADO',
  4680000,350000,5030000,'Práctica manual del CRUD');
INSERT INTO historial_estados (envio_id,estado,fecha,observacion)
SELECT id,estado,fecha_registro,'Registro inicial de práctica'
FROM envios WHERE guia='PRUEBA-CRUD';

-- R  READ: muestra el envío y los nombres de las tablas relacionadas.
SELECT e.guia, r.nombre AS remitente, d.nombre AS destinatario,
       c.ciudad AS destino, t.nombre AS mercancia,
       e.unidades,e.peso_gramos/1000.0 AS peso_kg,
       e.total_centavos/100.0 AS total_COP, e.estado
FROM envios e
JOIN clientes r ON r.id=e.remitente_id
JOIN clientes d ON d.id=e.destinatario_id
JOIN destinos c ON c.id=e.destino_id
JOIN tipos_mercancia t ON t.id=e.tipo_mercancia_id
WHERE e.guia='PRUEBA-CRUD';

-- U  UPDATE: cambia el estado y registra el cambio dentro de la transacción.
UPDATE envios SET estado='EN_TRANSITO' WHERE guia='PRUEBA-CRUD';
INSERT INTO historial_estados (envio_id,estado,fecha,observacion)
SELECT id,estado,strftime('%Y-%m-%dT%H:%M:%S','now','-5 hours'),
       'Cambio de estado de práctica'
FROM envios WHERE guia='PRUEBA-CRUD';
SELECT h.estado,h.fecha,h.observacion
FROM historial_estados h JOIN envios e ON e.id=h.envio_id
WHERE e.guia='PRUEBA-CRUD' ORDER BY h.id;

-- D  DELETE: borra únicamente la guía de práctica y su historial en cascada.
DELETE FROM envios WHERE guia='PRUEBA-CRUD';
SELECT COUNT(*) AS registros_de_prueba_restantes
FROM envios WHERE guia='PRUEBA-CRUD';

-- Deshace toda esta práctica. No reemplaces por COMMIT en tu base de entrega.
ROLLBACK;

-- Estas comprobaciones no modifican datos.
PRAGMA integrity_check;
PRAGMA foreign_key_check;
