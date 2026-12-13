
USE aseomayorista_db;

START TRANSACTION;

-- =====================================================
-- 1. INSERTAR 10 CATEGORIAS
-- =====================================================

INSERT IGNORE INTO categorias (nombre, descripcion, activo)
VALUES
('Detergentes', 'Detergentes liquidos y en polvo', 1),
('Desinfectantes', 'Productos para desinfeccion', 1),
('Papeles', 'Papel higienico, toallas y servilletas', 1),
('Bolsas', 'Bolsas para basura y residuos', 1),
('Accesorios de limpieza', 'Accesorios para limpieza', 1),
('Utensilios', 'Utensilios de aseo industrial y comercial', 1),
('Quimicos industriales', 'Productos quimicos industriales', 1),
('Aromatizantes', 'Productos para aromatizar ambientes', 1),
('Proteccion personal', 'Elementos de proteccion personal', 1),
('Equipos de limpieza', 'Equipos y herramientas de limpieza', 1);

-- =====================================================
-- 2. INSERTAR 10 PROVEEDORES
-- Datos ficticios para pruebas
-- =====================================================

INSERT IGNORE INTO proveedores
(rut, razon_social, telefono, email, direccion, activo)
VALUES
('76000001-9', 'Distribuidora Limpio SpA', '+56951110001', 'ventas1@proveedor.cl', 'Valparaiso', 1),
('76000002-7', 'Comercial Aseo Total Ltda', '+56951110002', 'ventas2@proveedor.cl', 'Vina del Mar', 1),
('76000003-5', 'Productos Higienicos Chile', '+56951110003', 'ventas3@proveedor.cl', 'Santiago', 1),
('76000004-3', 'Distribuidora Industrial Sur', '+56951110004', 'ventas4@proveedor.cl', 'Concepcion', 1),
('76000005-1', 'Importadora Brillo SpA', '+56951110005', 'ventas5@proveedor.cl', 'Quilpue', 1),
('76000006-K', 'Comercial Sanitaria Chile', '+56951110006', 'ventas6@proveedor.cl', 'Rancagua', 1),
('76000007-8', 'Mayorista del Aseo Ltda', '+56951110007', 'ventas7@proveedor.cl', 'Talca', 1),
('76000008-6', 'Insumos Profesionales SpA', '+56951110008', 'ventas8@proveedor.cl', 'La Serena', 1),
('76000009-4', 'Distribuidora EcoClean', '+56951110009', 'ventas9@proveedor.cl', 'Temuco', 1),
('76000010-8', 'Comercial Higiene Integral', '+56951110010', 'ventas10@proveedor.cl', 'Antofagasta', 1);

-- =====================================================
-- 3. INSERTAR 20 CLIENTES
-- Datos ficticios para pruebas
-- =====================================================

INSERT IGNORE INTO clientes
(rut, razon_social, telefono, email, direccion, activo)
VALUES
('77000001-7', 'Comercial San Martin', '+56952220001', 'cliente1@correo.cl', 'Valparaiso', 1),
('77000002-5', 'Minimarket Central', '+56952220002', 'cliente2@correo.cl', 'Vina del Mar', 1),
('77000003-3', 'Restaurante El Puerto', '+56952220003', 'cliente3@correo.cl', 'Valparaiso', 1),
('77000004-1', 'Hotel Costa Azul', '+56952220004', 'cliente4@correo.cl', 'Concon', 1),
('77000005-K', 'Servicios Integrales Sur', '+56952220005', 'cliente5@correo.cl', 'Quilpue', 1),
('77000006-8', 'Comercial Los Aromos', '+56952220006', 'cliente6@correo.cl', 'Villa Alemana', 1),
('77000007-6', 'Distribuidora La Estrella', '+56952220007', 'cliente7@correo.cl', 'Santiago', 1),
('77000008-4', 'Panaderia El Trigal', '+56952220008', 'cliente8@correo.cl', 'Valparaiso', 1),
('77000009-2', 'Colegio Nueva Esperanza', '+56952220009', 'cliente9@correo.cl', 'Vina del Mar', 1),
('77000010-6', 'Clinica Vida Sana', '+56952220010', 'cliente10@correo.cl', 'Santiago', 1),
('77000011-4', 'Comercial Los Pinos', '+56952220011', 'cliente11@correo.cl', 'Quilpue', 1),
('77000012-2', 'Restaurante Buen Sabor', '+56952220012', 'cliente12@correo.cl', 'Concon', 1),
('77000013-0', 'Hotel Plaza Mayor', '+56952220013', 'cliente13@correo.cl', 'Santiago', 1),
('77000014-9', 'Servicios Marinos SpA', '+56952220014', 'cliente14@correo.cl', 'Valparaiso', 1),
('77000015-7', 'Comercial El Roble', '+56952220015', 'cliente15@correo.cl', 'Villa Alemana', 1),
('77000016-5', 'Minimarket La Familia', '+56952220016', 'cliente16@correo.cl', 'Quilpue', 1),
('77000017-3', 'Centro Educativo Futuro', '+56952220017', 'cliente17@correo.cl', 'Vina del Mar', 1),
('77000018-1', 'Constructora Horizonte', '+56952220018', 'cliente18@correo.cl', 'Santiago', 1),
('77000019-K', 'Comercial Los Andes', '+56952220019', 'cliente19@correo.cl', 'Los Andes', 1),
('77000020-3', 'Servicios Empresariales Chile', '+56952220020', 'cliente20@correo.cl', 'Valparaiso', 1);

-- =====================================================
-- 4. TABLAS TEMPORALES PARA GENERAR LOS PRODUCTOS
-- =====================================================

CREATE TEMPORARY TABLE tmp_numeros (
    n INT PRIMARY KEY
);

CREATE TEMPORARY TABLE tmp_categorias (
    orden INT PRIMARY KEY,
    nombre VARCHAR(100)
);

CREATE TEMPORARY TABLE tmp_proveedores (
    orden INT PRIMARY KEY,
    rut VARCHAR(15)
);

INSERT INTO tmp_numeros (n)
VALUES
(1),(2),(3),(4),(5),(6),(7),(8),(9),(10),
(11),(12),(13),(14),(15),(16),(17),(18),(19),(20),
(21),(22),(23),(24),(25),(26),(27),(28),(29),(30),
(31),(32),(33),(34),(35),(36),(37),(38),(39),(40),
(41),(42),(43),(44),(45),(46),(47),(48),(49),(50),
(51),(52),(53),(54),(55),(56),(57),(58),(59),(60),
(61),(62),(63),(64),(65),(66),(67),(68),(69),(70),
(71),(72),(73),(74),(75),(76),(77),(78),(79),(80),
(81),(82),(83),(84),(85),(86),(87),(88),(89),(90),
(91),(92),(93),(94),(95),(96),(97),(98),(99),(100);

INSERT INTO tmp_categorias (orden, nombre)
VALUES
(1, 'Detergentes'),
(2, 'Desinfectantes'),
(3, 'Papeles'),
(4, 'Bolsas'),
(5, 'Accesorios de limpieza'),
(6, 'Utensilios'),
(7, 'Quimicos industriales'),
(8, 'Aromatizantes'),
(9, 'Proteccion personal'),
(10, 'Equipos de limpieza');

INSERT INTO tmp_proveedores (orden, rut)
VALUES
(1, '76000001-9'),
(2, '76000002-7'),
(3, '76000003-5'),
(4, '76000004-3'),
(5, '76000005-1'),
(6, '76000006-K'),
(7, '76000007-8'),
(8, '76000008-6'),
(9, '76000009-4'),
(10, '76000010-8');

-- =====================================================
-- 5. INSERTAR 100 PRODUCTOS
-- 10 productos por categoria
-- =====================================================

INSERT INTO productos
(
    codigo,
    nombre,
    descripcion,
    precio_compra,
    precio_venta,
    stock,
    stock_minimo,
    id_categoria,
    id_proveedor,
    activo
)
SELECT
    CONCAT('DEMO-ASEO-', LPAD(n.n, 3, '0')),

    CONCAT(
        CASE tc.orden
            WHEN 1 THEN 'Detergente industrial'
            WHEN 2 THEN 'Desinfectante'
            WHEN 3 THEN 'Papel higienico'
            WHEN 4 THEN 'Bolsa de basura'
            WHEN 5 THEN 'Accesorio de limpieza'
            WHEN 6 THEN 'Utensilio de aseo'
            WHEN 7 THEN 'Quimico industrial'
            WHEN 8 THEN 'Aromatizante ambiental'
            WHEN 9 THEN 'Proteccion personal'
            WHEN 10 THEN 'Equipo de limpieza'
        END,
        ' ',
        LPAD(MOD(n.n - 1, 10) + 1, 2, '0')
    ),

    CONCAT(
        'Producto de prueba de la categoria ',
        tc.nombre,
        '. Registro de demostracion.'
    ),

    1000 + (n.n * 125),

    ROUND((1000 + (n.n * 125)) * 1.35, 2),

    20 + MOD(n.n * 7, 181),

    5 + MOD(n.n, 16),

    c.id_categoria,

    p.id_proveedor,

    1

FROM tmp_numeros n

INNER JOIN tmp_categorias tc
    ON tc.orden = FLOOR((n.n - 1) / 10) + 1

INNER JOIN categorias c
    ON c.nombre = tc.nombre

INNER JOIN tmp_proveedores tp
    ON tp.orden = MOD(n.n - 1, 10) + 1

INNER JOIN proveedores p
    ON p.rut = tp.rut

WHERE NOT EXISTS (
    SELECT 1
    FROM productos existente
    WHERE existente.codigo =
        CONCAT('DEMO-ASEO-', LPAD(n.n, 3, '0'))
);

-- =====================================================
-- 6. ELIMINAR TABLAS TEMPORALES
-- =====================================================

DROP TEMPORARY TABLE IF EXISTS tmp_numeros;
DROP TEMPORARY TABLE IF EXISTS tmp_categorias;
DROP TEMPORARY TABLE IF EXISTS tmp_proveedores;

COMMIT;

-- =====================================================
-- 7. VERIFICAR LOS REGISTROS
-- =====================================================

SELECT 'CATEGORIAS' AS tabla, COUNT(*) AS total
FROM categorias

UNION ALL

SELECT 'PROVEEDORES', COUNT(*)
FROM proveedores

UNION ALL

SELECT 'CLIENTES', COUNT(*)
FROM clientes

UNION ALL

SELECT 'PRODUCTOS', COUNT(*)
FROM productos;
