-- DATOS FICTICIOS PARA EL PROYECTO ACADÉMICO. No son clientes ni tarifas reales.
-- Ejecutar una sola vez en una base NUEVA, después de 01_crear_tablas.sql.
-- No borra ni reemplaza registros: si ya hay datos, no vuelvas a cargar este script.
-- Fechas locales de Colombia. Unidades físicas enteras, peso total en gramos y dinero en centavos de COP.
PRAGMA foreign_keys = ON;

INSERT INTO clientes (id,documento,nombre,telefono,direccion) VALUES
 (1,'900000001','Comercial Andina','3000000001','Calle 36 # 15-22, Bucaramanga'),
 (2,'900000002','Papelería Horizonte','3000000002','Carrera 7 # 22-16, Bogotá'),
 (3,'900000003','Distribuciones Norte','3000000003','Calle 10 # 5-42, Cúcuta'),
 (4,'1099000004','Laura Pérez','3000000004','Carrera 80 # 45-20, Medellín'),
 (5,'900000005','Repuestos El Parque','3000000005','Calle 45 # 27-30, Bucaramanga'),
 (6,'900000006','Librería Capital','3000000006','Carrera 13 # 54-28, Bogotá'),
 (7,'1099000007','Carlos Ramírez','3000000007','Avenida 6 # 13-18, Cúcuta'),
 (8,'1099000008','Camila Torres','3000000008','Calle 30 # 76-15, Medellín'),
 (9,'1099000009','Diana Rojas','3000000009','Carrera 27 # 42-10, Bucaramanga'),
 (10,'900000010','Tecnología Andes','3000000010','Calle 72 # 10-34, Bogotá');

-- La base se cobra por unidad e incluye hasta 30 kg por unidad.
-- tarifa_kg_centavos solo se aplica al peso que exceda unidades x 30 kg.
INSERT INTO destinos (id,ciudad,tarifa_base_centavos,tarifa_kg_centavos) VALUES
 (1,'Bucaramanga',1000000,120000),
 (2,'Cúcuta',1200000,150000),
 (3,'Bogotá',1500000,180000),
 (4,'Medellín',1600000,200000);

INSERT INTO tipos_mercancia (id,nombre,recargo_porcentaje) VALUES
 (1,'General',0),
 (2,'Frágil',20),
 (3,'Documentos',0);

-- Guías 1 a 12: tres envíos en cada uno de los cuatro estados.
INSERT INTO envios (id,guia,fecha_registro,remitente_id,destinatario_id,destino_id,tipo_mercancia_id,unidades,peso_gramos,valor_declarado_centavos,direccion_entrega,estado,flete_centavos,seguro_centavos,total_centavos,observaciones) VALUES
 (1,'ENV-000001','2026-10-07T08:00:00',1,2,3,1,2,10000,45000000,'Carrera 7 # 22-16, Bogotá','ENTREGADO',3000000,450000,3450000,'Dos cajas de papelería'),
 (2,'ENV-000002','2026-10-08T09:00:00',2,3,2,1,1,7500,30000000,'Calle 10 # 5-42, Cúcuta','ENTREGADO',1200000,300000,1500000,'Caja con útiles de oficina'),
 (3,'ENV-000003','2026-10-09T10:00:00',3,4,4,2,1,4000,50000000,'Carrera 80 # 45-20, Medellín','ENTREGADO',1920000,500000,2420000,'Vajilla protegida en una caja'),
 (4,'ENV-000004','2026-10-12T08:00:00',4,5,1,1,2,12000,60000000,'Calle 45 # 27-30, Bucaramanga','EN_REPARTO',2000000,600000,2600000,'Dos cajas de repuestos'),
 (5,'ENV-000005','2026-10-13T09:00:00',5,6,3,3,1,500,0,'Carrera 13 # 54-28, Bogotá','EN_REPARTO',1500000,0,1500000,'Sobre con documentos comerciales'),
 (6,'ENV-000006','2026-10-13T10:00:00',6,7,2,1,1,6800,25000000,'Avenida 6 # 13-18, Cúcuta','EN_REPARTO',1200000,250000,1450000,'Caja con libros'),
 (7,'ENV-000007','2026-10-14T11:00:00',7,8,4,2,1,8000,70000000,'Calle 30 # 76-15, Medellín','EN_TRANSITO',1920000,700000,2620000,'Lámpara embalada con protección'),
 (8,'ENV-000008','2026-10-15T08:00:00',8,9,1,1,3,15000,90000000,'Carrera 27 # 42-10, Bucaramanga','EN_TRANSITO',3000000,900000,3900000,'Tres cajas con artículos de hogar'),
 (9,'ENV-000009','2026-10-15T09:00:00',9,10,3,2,1,2500,20000000,'Calle 72 # 10-34, Bogotá','EN_TRANSITO',1800000,200000,2000000,'Accesorios electrónicos protegidos'),
 (10,'ENV-000010','2026-10-16T08:00:00',10,1,1,3,1,250,0,'Calle 36 # 15-22, Bucaramanga','REGISTRADO',1000000,0,1000000,'Sobre con documentos administrativos'),
 (11,'ENV-000011','2026-10-16T09:00:00',1,7,2,1,4,20000,120000000,'Avenida 6 # 13-18, Cúcuta','REGISTRADO',4800000,1200000,6000000,'Cuatro cajas de mercancía general'),
 (12,'ENV-000012','2026-10-16T10:30:00',3,4,4,2,1,3750,45000000,'Carrera 80 # 45-20, Medellín','REGISTRADO',1920000,450000,2370000,'Artículos de vidrio con protección');

-- Cada historial empieza en Registrado y termina en el estado actual del envío.
INSERT INTO historial_estados (id,envio_id,estado,fecha,observacion) VALUES
 (1,1,'REGISTRADO','2026-10-07T08:00:00','Registro inicial del envío'),
 (2,1,'EN_TRANSITO','2026-10-07T17:00:00','Salida hacia la ciudad de destino'),
 (3,1,'EN_REPARTO','2026-10-08T08:00:00','Asignado a ruta de reparto'),
 (4,1,'ENTREGADO','2026-10-08T11:00:00','Entrega confirmada por el destinatario'),
 (5,2,'REGISTRADO','2026-10-08T09:00:00','Registro inicial del envío'),
 (6,2,'EN_TRANSITO','2026-10-08T18:00:00','Salida hacia la ciudad de destino'),
 (7,2,'EN_REPARTO','2026-10-09T08:30:00','Asignado a ruta de reparto'),
 (8,2,'ENTREGADO','2026-10-09T14:00:00','Entrega confirmada por el destinatario'),
 (9,3,'REGISTRADO','2026-10-09T10:00:00','Registro inicial del envío'),
 (10,3,'EN_TRANSITO','2026-10-09T19:00:00','Salida hacia la ciudad de destino'),
 (11,3,'EN_REPARTO','2026-10-10T09:00:00','Asignado a ruta de reparto'),
 (12,3,'ENTREGADO','2026-10-10T12:00:00','Entrega confirmada por el destinatario'),
 (13,4,'REGISTRADO','2026-10-12T08:00:00','Registro inicial del envío'),
 (14,4,'EN_TRANSITO','2026-10-13T07:00:00','Salida hacia la ciudad de destino'),
 (15,4,'EN_REPARTO','2026-10-16T08:00:00','Asignado a ruta de reparto'),
 (16,5,'REGISTRADO','2026-10-13T09:00:00','Registro inicial del envío'),
 (17,5,'EN_TRANSITO','2026-10-14T06:00:00','Salida hacia la ciudad de destino'),
 (18,5,'EN_REPARTO','2026-10-16T08:30:00','Asignado a ruta de reparto'),
 (19,6,'REGISTRADO','2026-10-13T10:00:00','Registro inicial del envío'),
 (20,6,'EN_TRANSITO','2026-10-14T07:00:00','Salida hacia la ciudad de destino'),
 (21,6,'EN_REPARTO','2026-10-16T09:00:00','Asignado a ruta de reparto'),
 (22,7,'REGISTRADO','2026-10-14T11:00:00','Registro inicial del envío'),
 (23,7,'EN_TRANSITO','2026-10-15T06:00:00','Salida hacia la ciudad de destino'),
 (24,8,'REGISTRADO','2026-10-15T08:00:00','Registro inicial del envío'),
 (25,8,'EN_TRANSITO','2026-10-16T06:00:00','Salida hacia la ciudad de destino'),
 (26,9,'REGISTRADO','2026-10-15T09:00:00','Registro inicial del envío'),
 (27,9,'EN_TRANSITO','2026-10-16T07:00:00','Salida hacia la ciudad de destino'),
 (28,10,'REGISTRADO','2026-10-16T08:00:00','Registro inicial del envío'),
 (29,11,'REGISTRADO','2026-10-16T09:00:00','Registro inicial del envío'),
 (30,12,'REGISTRADO','2026-10-16T10:30:00','Registro inicial del envío');

-- En DB Browser, pulsa Escribir cambios al terminar la carga.
