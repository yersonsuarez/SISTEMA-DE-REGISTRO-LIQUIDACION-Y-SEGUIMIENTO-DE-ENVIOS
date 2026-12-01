-- Sistema de Registro, Liquidación y Seguimiento de Envíos
-- SQLite. Importar primero este archivo y después 02_datos_ejemplo.sql.
-- Valores monetarios en centavos de COP y peso en gramos para evitar
-- errores de precisión de los números de punto flotante.
PRAGMA foreign_keys = ON;

CREATE TABLE IF NOT EXISTS clientes (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    documento TEXT NOT NULL UNIQUE CHECK (length(trim(documento)) BETWEEN 3 AND 20),
    nombre TEXT NOT NULL CHECK (length(trim(nombre)) BETWEEN 3 AND 100),
    telefono TEXT NOT NULL CHECK (length(trim(telefono)) BETWEEN 7 AND 20),
    direccion TEXT NOT NULL CHECK (length(trim(direccion)) BETWEEN 5 AND 160)
);

CREATE TABLE IF NOT EXISTS destinos (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    ciudad TEXT NOT NULL UNIQUE,
    tarifa_base_centavos INTEGER NOT NULL CHECK (tarifa_base_centavos >= 0),
    tarifa_kg_centavos INTEGER NOT NULL CHECK (tarifa_kg_centavos >= 0)
);

CREATE TABLE IF NOT EXISTS tipos_mercancia (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    nombre TEXT NOT NULL UNIQUE,
    recargo_porcentaje INTEGER NOT NULL CHECK (recargo_porcentaje BETWEEN 0 AND 100)
);

CREATE TABLE IF NOT EXISTS envios (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    guia TEXT NOT NULL UNIQUE,
    fecha_registro TEXT NOT NULL,
    remitente_id INTEGER NOT NULL REFERENCES clientes(id) ON DELETE RESTRICT,
    destinatario_id INTEGER NOT NULL REFERENCES clientes(id) ON DELETE RESTRICT,
    destino_id INTEGER NOT NULL REFERENCES destinos(id) ON DELETE RESTRICT,
    tipo_mercancia_id INTEGER NOT NULL REFERENCES tipos_mercancia(id) ON DELETE RESTRICT,
    unidades INTEGER NOT NULL CHECK (typeof(unidades) = 'integer' AND unidades BETWEEN 1 AND 9999),
    peso_gramos INTEGER NOT NULL CHECK (typeof(peso_gramos) = 'integer' AND peso_gramos BETWEEN 1 AND 100000000),
    valor_declarado_centavos INTEGER NOT NULL CHECK (typeof(valor_declarado_centavos) = 'integer' AND valor_declarado_centavos BETWEEN 0 AND 1000000000000),
    direccion_entrega TEXT NOT NULL CHECK (length(trim(direccion_entrega)) BETWEEN 5 AND 160),
    estado TEXT NOT NULL CHECK (estado IN ('REGISTRADO','EN_TRANSITO','EN_REPARTO','ENTREGADO')),
    flete_centavos INTEGER NOT NULL CHECK (typeof(flete_centavos) = 'integer' AND flete_centavos >= 0),
    seguro_centavos INTEGER NOT NULL CHECK (typeof(seguro_centavos) = 'integer' AND seguro_centavos >= 0),
    total_centavos INTEGER NOT NULL CHECK (typeof(total_centavos) = 'integer' AND total_centavos = flete_centavos + seguro_centavos),
    observaciones TEXT NOT NULL DEFAULT '' CHECK (length(observaciones) <= 255),
    CHECK (remitente_id <> destinatario_id)
);

CREATE TABLE IF NOT EXISTS historial_estados (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    envio_id INTEGER NOT NULL REFERENCES envios(id) ON DELETE CASCADE,
    estado TEXT NOT NULL CHECK (estado IN ('REGISTRADO','EN_TRANSITO','EN_REPARTO','ENTREGADO')),
    fecha TEXT NOT NULL,
    observacion TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS usuarios (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    usuario TEXT NOT NULL UNIQUE COLLATE NOCASE,
    sal TEXT NOT NULL,
    clave_hash TEXT NOT NULL,
    nombre TEXT NOT NULL,
    rol TEXT NOT NULL CHECK (rol IN ('ADMIN','OPERADOR','CLIENTE')),
    cliente_id INTEGER REFERENCES clientes(id) ON DELETE RESTRICT,
    activo INTEGER NOT NULL DEFAULT 1 CHECK (activo IN (0,1)),
    ultimo_acceso TEXT,
    CHECK ((rol='CLIENTE' AND cliente_id IS NOT NULL) OR (rol<>'CLIENTE' AND cliente_id IS NULL))
);

CREATE INDEX IF NOT EXISTS idx_envios_destino ON envios(destino_id);
CREATE INDEX IF NOT EXISTS idx_envios_estado ON envios(estado);
CREATE INDEX IF NOT EXISTS idx_historial_envio ON historial_estados(envio_id, id);
PRAGMA user_version = 5;
