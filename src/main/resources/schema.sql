-- ============================================================================
-- BASE DE DATOS: SISTEMA DE GESTION DE RETORNOS Y STOCK CRITICO - BACKUS
-- Motor: MySQL 8.0+ | Contraseñas almacenadas como hash SHA-256 (clave demo: 123456)
-- ============================================================================

-- La base backus_retornos se crea desde la URL JDBC (createDatabaseIfNotExist=true)

CREATE TABLE IF NOT EXISTS centro (
    id_centro INT AUTO_INCREMENT PRIMARY KEY,
    codigo_centro VARCHAR(20) NOT NULL UNIQUE,
    nombre_centro VARCHAR(100) NOT NULL,
    activo BOOLEAN NOT NULL DEFAULT TRUE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS usuario (
    id_usuario INT AUTO_INCREMENT PRIMARY KEY,
    id_centro INT NOT NULL,
    login VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    nombre_completo VARCHAR(100) NOT NULL,
    rol VARCHAR(30) NOT NULL CHECK (rol IN ('Administrador', 'Recepcionista', 'Operario', 'Supervisor')),
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT fk_usuario_centro FOREIGN KEY (id_centro) REFERENCES centro(id_centro)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS transportista (
    id_transportista INT AUTO_INCREMENT PRIMARY KEY,
    codigo_transportista VARCHAR(20) NOT NULL UNIQUE,
    nombre_transportista VARCHAR(100) NOT NULL,
    activo BOOLEAN NOT NULL DEFAULT TRUE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS articulo (
    id_articulo INT AUTO_INCREMENT PRIMARY KEY,
    codigo_articulo VARCHAR(20) NOT NULL UNIQUE,
    nombre_articulo VARCHAR(100) NOT NULL,
    tipo_articulo VARCHAR(50) NOT NULL,
    unidad_medida VARCHAR(20) NOT NULL,
    activo BOOLEAN NOT NULL DEFAULT TRUE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS recepcion (
    id_recepcion INT AUTO_INCREMENT PRIMARY KEY,
    id_centro INT NOT NULL,
    id_transportista INT NOT NULL,
    id_usuario_responsable INT NOT NULL,
    numero_recepcion VARCHAR(30) NOT NULL UNIQUE,
    numero_guia VARCHAR(30) NOT NULL UNIQUE,
    placa_camion VARCHAR(15) NOT NULL,
    fecha_recepcion TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    estado VARCHAR(20) NOT NULL DEFAULT 'Confirmado',
    CONSTRAINT fk_recepcion_centro FOREIGN KEY (id_centro) REFERENCES centro(id_centro),
    CONSTRAINT fk_recepcion_transportista FOREIGN KEY (id_transportista) REFERENCES transportista(id_transportista),
    CONSTRAINT fk_recepcion_usuario FOREIGN KEY (id_usuario_responsable) REFERENCES usuario(id_usuario)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS detalle_recepcion (
    id_detalle_recepcion INT AUTO_INCREMENT PRIMARY KEY,
    id_recepcion INT NOT NULL,
    id_articulo INT NOT NULL,
    cantidad_declarada INT NOT NULL CHECK (cantidad_declarada >= 0),
    cantidad_util INT NOT NULL CHECK (cantidad_util >= 0),
    cantidad_danada INT NOT NULL DEFAULT 0 CHECK (cantidad_danada >= 0),
    observacion VARCHAR(255) NULL,
    CONSTRAINT fk_det_rec_recepcion FOREIGN KEY (id_recepcion) REFERENCES recepcion(id_recepcion),
    CONSTRAINT fk_det_rec_articulo FOREIGN KEY (id_articulo) REFERENCES articulo(id_articulo)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS despacho (
    id_despacho INT AUTO_INCREMENT PRIMARY KEY,
    id_centro INT NOT NULL,
    id_usuario_responsable INT NOT NULL,
    referencia_unica VARCHAR(30) NOT NULL UNIQUE,
    destino VARCHAR(100) NOT NULL,
    fecha_despacho TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    estado VARCHAR(20) NOT NULL DEFAULT 'Confirmado',
    CONSTRAINT fk_despacho_centro FOREIGN KEY (id_centro) REFERENCES centro(id_centro),
    CONSTRAINT fk_despacho_usuario FOREIGN KEY (id_usuario_responsable) REFERENCES usuario(id_usuario)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS detalle_despacho (
    id_detalle_despacho INT AUTO_INCREMENT PRIMARY KEY,
    id_despacho INT NOT NULL,
    id_articulo INT NOT NULL,
    cantidad_salida INT NOT NULL CHECK (cantidad_salida > 0),
    observacion VARCHAR(255) NULL,
    CONSTRAINT fk_det_des_despacho FOREIGN KEY (id_despacho) REFERENCES despacho(id_despacho),
    CONSTRAINT fk_det_des_articulo FOREIGN KEY (id_articulo) REFERENCES articulo(id_articulo)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS existencia (
    id_existencia INT AUTO_INCREMENT PRIMARY KEY,
    id_centro INT NOT NULL,
    id_articulo INT NOT NULL,
    saldo_disponible INT NOT NULL DEFAULT 0,
    saldo_merma INT NOT NULL DEFAULT 0,
    umbral_critico INT NOT NULL DEFAULT 500,
    umbral_preventivo INT NOT NULL DEFAULT 1000,
    fecha_actualizacion TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_centro_articulo (id_centro, id_articulo),
    CONSTRAINT fk_existencia_centro FOREIGN KEY (id_centro) REFERENCES centro(id_centro),
    CONSTRAINT fk_existencia_articulo FOREIGN KEY (id_articulo) REFERENCES articulo(id_articulo)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS movimiento (
    id_movimiento INT AUTO_INCREMENT PRIMARY KEY,
    id_existencia INT NOT NULL,
    id_usuario_responsable INT NOT NULL,
    id_detalle_recepcion INT NULL,
    id_detalle_despacho INT NULL,
    tipo_operacion VARCHAR(30) NOT NULL CHECK (tipo_operacion IN ('RECEPCION', 'DESPACHO', 'AJUSTE')),
    estado_inventario VARCHAR(30) NOT NULL,
    variacion_saldo INT NOT NULL,
    fecha_movimiento TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_movimiento_existencia FOREIGN KEY (id_existencia) REFERENCES existencia(id_existencia),
    CONSTRAINT fk_movimiento_usuario FOREIGN KEY (id_usuario_responsable) REFERENCES usuario(id_usuario),
    CONSTRAINT fk_movimiento_det_rec FOREIGN KEY (id_detalle_recepcion) REFERENCES detalle_recepcion(id_detalle_recepcion),
    CONSTRAINT fk_movimiento_det_des FOREIGN KEY (id_detalle_despacho) REFERENCES detalle_despacho(id_detalle_despacho)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS alerta (
    id_alerta INT AUTO_INCREMENT PRIMARY KEY,
    id_existencia INT NOT NULL,
    nivel_alerta VARCHAR(20) NOT NULL CHECK (nivel_alerta IN ('ROJO', 'AMARILLO', 'VERDE')),
    fecha_apertura TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_cierre TIMESTAMP NULL,
    estado VARCHAR(20) NOT NULL DEFAULT 'Abierta' CHECK (estado IN ('Abierta', 'Cerrada')),
    CONSTRAINT fk_alerta_existencia FOREIGN KEY (id_existencia) REFERENCES existencia(id_existencia)
) ENGINE=InnoDB;

INSERT IGNORE INTO centro (id_centro, codigo_centro, nombre_centro, activo) VALUES
(1, 'CD-ATE-01', 'Centro de Distribución Ate - Lima', TRUE),
(2, 'CD-ARE-01', 'Centro de Distribución Arequipa', TRUE);

INSERT IGNORE INTO usuario (id_usuario, id_centro, login, password_hash, nombre_completo, rol, activo) VALUES
(1, 1, 'admin', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 'Administrador General', 'Administrador', TRUE),
(2, 1, 'gperez', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 'GianCarlos Perez', 'Supervisor', TRUE),
(3, 1, 'recep01', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 'Carlos Mendoza (Chequeador Patio)', 'Recepcionista', TRUE),
(4, 1, 'oper01', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 'Luis Torres (Despacho)', 'Operario', TRUE);

INSERT IGNORE INTO transportista (id_transportista, codigo_transportista, nombre_transportista, activo) VALUES
(1, 'TR-001', 'Transportes Logísticos del Sur S.A.C.', TRUE),
(2, 'TR-002', 'Carga Pesada Ransa Perú', TRUE);

INSERT IGNORE INTO articulo (id_articulo, codigo_articulo, nombre_articulo, tipo_articulo, unidad_medida, activo) VALUES
(1, 'ENV-620-CJ', 'Caja Plástica + 12 Botellas Vidrio 620ml (Cristal/Pilsen)', 'Envase Retornable', 'Cajas', TRUE),
(2, 'ENV-330-CJ', 'Caja Plástica + 24 Botellas Vidrio 330ml', 'Envase Retornable', 'Cajas', TRUE),
(3, 'PAL-MAD-01', 'Paleta de Madera Estándar Backus', 'Paleta', 'Unidades', TRUE);

INSERT IGNORE INTO existencia (id_existencia, id_centro, id_articulo, saldo_disponible, saldo_merma, umbral_critico, umbral_preventivo) VALUES
(1, 1, 1, 450, 12, 500, 1000),
(2, 1, 2, 1200, 5, 400, 800),
(3, 1, 3, 600, 2, 300, 600);

INSERT IGNORE INTO existencia (id_existencia, id_centro, id_articulo, saldo_disponible, saldo_merma, umbral_critico, umbral_preventivo) VALUES
(4, 2, 1, 900, 3, 500, 1000),
(5, 2, 2, 300, 1, 400, 800),
(6, 2, 3, 700, 0, 300, 600);

INSERT IGNORE INTO alerta (id_alerta, id_existencia, nivel_alerta, estado) VALUES
(1, 1, 'ROJO', 'Abierta'),
(2, 5, 'ROJO', 'Abierta'),
(3, 4, 'AMARILLO', 'Abierta');
