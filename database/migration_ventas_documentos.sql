-- Migración idempotente para MySQL 8 y phpMyAdmin.
-- Agrega las columnas que falten, modifica las existentes y evita índices duplicados.
-- Realice un respaldo de la base de datos antes de ejecutar este archivo.

USE aseomayorista_db;

-- tipo_documento
SET @existe_columna = (
    SELECT COUNT(*)
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'ventas'
      AND COLUMN_NAME = 'tipo_documento'
);
SET @sentencia = IF(
    @existe_columna > 0,
    'ALTER TABLE ventas MODIFY COLUMN tipo_documento ENUM(''BOLETA'',''FACTURA'') NOT NULL DEFAULT ''BOLETA''',
    'ALTER TABLE ventas ADD COLUMN tipo_documento ENUM(''BOLETA'',''FACTURA'') NOT NULL DEFAULT ''BOLETA'''
);
PREPARE migracion FROM @sentencia;
EXECUTE migracion;
DEALLOCATE PREPARE migracion;

-- metodo_pago
SET @existe_columna = (
    SELECT COUNT(*)
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'ventas'
      AND COLUMN_NAME = 'metodo_pago'
);
SET @sentencia = IF(
    @existe_columna > 0,
    'ALTER TABLE ventas MODIFY COLUMN metodo_pago ENUM(''EFECTIVO'',''TARJETA'') NOT NULL DEFAULT ''EFECTIVO''',
    'ALTER TABLE ventas ADD COLUMN metodo_pago ENUM(''EFECTIVO'',''TARJETA'') NOT NULL DEFAULT ''EFECTIVO'''
);
PREPARE migracion FROM @sentencia;
EXECUTE migracion;
DEALLOCATE PREPARE migracion;

-- neto
SET @existe_columna = (
    SELECT COUNT(*)
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'ventas'
      AND COLUMN_NAME = 'neto'
);
SET @sentencia = IF(
    @existe_columna > 0,
    'ALTER TABLE ventas MODIFY COLUMN neto DECIMAL(12,2) NOT NULL DEFAULT 0',
    'ALTER TABLE ventas ADD COLUMN neto DECIMAL(12,2) NOT NULL DEFAULT 0'
);
PREPARE migracion FROM @sentencia;
EXECUTE migracion;
DEALLOCATE PREPARE migracion;

-- iva
SET @existe_columna = (
    SELECT COUNT(*)
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'ventas'
      AND COLUMN_NAME = 'iva'
);
SET @sentencia = IF(
    @existe_columna > 0,
    'ALTER TABLE ventas MODIFY COLUMN iva DECIMAL(12,2) NOT NULL DEFAULT 0',
    'ALTER TABLE ventas ADD COLUMN iva DECIMAL(12,2) NOT NULL DEFAULT 0'
);
PREPARE migracion FROM @sentencia;
EXECUTE migracion;
DEALLOCATE PREPARE migracion;

-- estado_sii
SET @existe_columna = (
    SELECT COUNT(*)
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'ventas'
      AND COLUMN_NAME = 'estado_sii'
);
SET @sentencia = IF(
    @existe_columna > 0,
    'ALTER TABLE ventas MODIFY COLUMN estado_sii VARCHAR(30) NOT NULL DEFAULT ''PENDIENTE''',
    'ALTER TABLE ventas ADD COLUMN estado_sii VARCHAR(30) NOT NULL DEFAULT ''PENDIENTE'''
);
PREPARE migracion FROM @sentencia;
EXECUTE migracion;
DEALLOCATE PREPARE migracion;

-- folio_sii
SET @existe_columna = (
    SELECT COUNT(*)
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'ventas'
      AND COLUMN_NAME = 'folio_sii'
);
SET @sentencia = IF(
    @existe_columna > 0,
    'ALTER TABLE ventas MODIFY COLUMN folio_sii VARCHAR(40) NULL',
    'ALTER TABLE ventas ADD COLUMN folio_sii VARCHAR(40) NULL'
);
PREPARE migracion FROM @sentencia;
EXECUTE migracion;
DEALLOCATE PREPARE migracion;

-- Índice por documento y fecha: no se crea si ya existe.
SET @existe_indice = (
    SELECT COUNT(*)
    FROM information_schema.STATISTICS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'ventas'
      AND INDEX_NAME = 'idx_ventas_documento'
);
SET @sentencia = IF(
    @existe_indice = 0,
    'CREATE INDEX idx_ventas_documento ON ventas(tipo_documento, fecha)',
    'SELECT ''El índice idx_ventas_documento ya existe'' AS mensaje'
);
PREPARE migracion FROM @sentencia;
EXECUTE migracion;
DEALLOCATE PREPARE migracion;

-- Índice por medio de pago y fecha: no se crea si ya existe.
SET @existe_indice = (
    SELECT COUNT(*)
    FROM information_schema.STATISTICS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'ventas'
      AND INDEX_NAME = 'idx_ventas_pago'
);
SET @sentencia = IF(
    @existe_indice = 0,
    'CREATE INDEX idx_ventas_pago ON ventas(metodo_pago, fecha)',
    'SELECT ''El índice idx_ventas_pago ya existe'' AS mensaje'
);
PREPARE migracion FROM @sentencia;
EXECUTE migracion;
DEALLOCATE PREPARE migracion;

-- Verificación manual posterior:
-- SHOW COLUMNS FROM ventas;
-- SHOW INDEX FROM ventas;
