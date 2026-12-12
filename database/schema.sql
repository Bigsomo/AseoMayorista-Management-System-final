CREATE DATABASE IF NOT EXISTS aseomayorista_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE aseomayorista_db;
CREATE TABLE categorias(id_categoria INT AUTO_INCREMENT PRIMARY KEY,nombre VARCHAR(100) NOT NULL UNIQUE,descripcion VARCHAR(255),activo TINYINT DEFAULT 1);
CREATE TABLE proveedores(id_proveedor INT AUTO_INCREMENT PRIMARY KEY,rut VARCHAR(15) UNIQUE NOT NULL,razon_social VARCHAR(150) NOT NULL,telefono VARCHAR(30),email VARCHAR(120),direccion VARCHAR(255),activo TINYINT DEFAULT 1);
CREATE TABLE clientes(id_cliente INT AUTO_INCREMENT PRIMARY KEY,rut VARCHAR(15) UNIQUE NOT NULL,razon_social VARCHAR(150) NOT NULL,telefono VARCHAR(30),email VARCHAR(120),direccion VARCHAR(255),activo TINYINT DEFAULT 1);
CREATE TABLE usuarios(id_usuario INT AUTO_INCREMENT PRIMARY KEY,nombre VARCHAR(120) NOT NULL,username VARCHAR(60) UNIQUE NOT NULL,password_hash VARCHAR(255) NOT NULL,rol ENUM('ADMIN','VENDEDOR','BODEGA') DEFAULT 'VENDEDOR',activo TINYINT DEFAULT 1);
CREATE TABLE productos(id_producto INT AUTO_INCREMENT PRIMARY KEY,codigo VARCHAR(40) UNIQUE NOT NULL,nombre VARCHAR(150) NOT NULL,descripcion VARCHAR(255),precio_compra DECIMAL(12,2) NOT NULL,precio_venta DECIMAL(12,2) NOT NULL,stock INT DEFAULT 0,stock_minimo INT DEFAULT 0,id_categoria INT NOT NULL,id_proveedor INT NULL,activo TINYINT DEFAULT 1,FOREIGN KEY(id_categoria) REFERENCES categorias(id_categoria),FOREIGN KEY(id_proveedor) REFERENCES proveedores(id_proveedor));
CREATE TABLE compras(id_compra INT AUTO_INCREMENT PRIMARY KEY,fecha DATETIME DEFAULT CURRENT_TIMESTAMP,id_proveedor INT NOT NULL,id_usuario INT NOT NULL,total DECIMAL(12,2) DEFAULT 0,estado VARCHAR(20) DEFAULT 'REGISTRADA',FOREIGN KEY(id_proveedor) REFERENCES proveedores(id_proveedor),FOREIGN KEY(id_usuario) REFERENCES usuarios(id_usuario));
CREATE TABLE detalle_compra(id_detalle INT AUTO_INCREMENT PRIMARY KEY,id_compra INT NOT NULL,id_producto INT NOT NULL,cantidad INT NOT NULL,precio_unitario DECIMAL(12,2) NOT NULL,FOREIGN KEY(id_compra) REFERENCES compras(id_compra),FOREIGN KEY(id_producto) REFERENCES productos(id_producto));
CREATE TABLE ventas(
    id_venta INT AUTO_INCREMENT PRIMARY KEY,
    fecha DATETIME DEFAULT CURRENT_TIMESTAMP,
    id_cliente INT NULL,
    id_usuario INT NOT NULL,
    tipo_documento ENUM('BOLETA','FACTURA') NOT NULL DEFAULT 'BOLETA',
    metodo_pago ENUM('EFECTIVO','TARJETA') NOT NULL DEFAULT 'EFECTIVO',
    neto DECIMAL(12,2) NOT NULL DEFAULT 0,
    iva DECIMAL(12,2) NOT NULL DEFAULT 0,
    total DECIMAL(12,2) NOT NULL DEFAULT 0,
    estado VARCHAR(20) DEFAULT 'REGISTRADA',
    estado_sii VARCHAR(30) NOT NULL DEFAULT 'PENDIENTE',
    folio_sii VARCHAR(40) NULL,
    FOREIGN KEY(id_cliente) REFERENCES clientes(id_cliente),
    FOREIGN KEY(id_usuario) REFERENCES usuarios(id_usuario)
);
CREATE TABLE detalle_venta(id_detalle INT AUTO_INCREMENT PRIMARY KEY,id_venta INT NOT NULL,id_producto INT NOT NULL,cantidad INT NOT NULL,precio_unitario DECIMAL(12,2) NOT NULL,FOREIGN KEY(id_venta) REFERENCES ventas(id_venta),FOREIGN KEY(id_producto) REFERENCES productos(id_producto));
CREATE TABLE movimientos_inventario(id_movimiento INT AUTO_INCREMENT PRIMARY KEY,id_producto INT NOT NULL,id_usuario INT NOT NULL,tipo_movimiento ENUM('ENTRADA','SALIDA','AJUSTE') NOT NULL,cantidad INT NOT NULL,fecha DATETIME DEFAULT CURRENT_TIMESTAMP,observacion VARCHAR(255),FOREIGN KEY(id_producto) REFERENCES productos(id_producto),FOREIGN KEY(id_usuario) REFERENCES usuarios(id_usuario));
INSERT INTO categorias(nombre) VALUES('Detergentes'),('Desinfectantes'),('Accesorios'),('Papeles'),('Bolsas');

CREATE INDEX idx_productos_nombre ON productos(nombre);
CREATE INDEX idx_ventas_fecha ON ventas(fecha);
CREATE INDEX idx_compras_fecha ON compras(fecha);

-- Índices y restricciones adicionales para los flujos de venta y administración.
CREATE INDEX idx_usuarios_rol_activo ON usuarios(rol,activo);
CREATE INDEX idx_detalle_venta_venta ON detalle_venta(id_venta);
CREATE INDEX idx_movimientos_producto_fecha ON movimientos_inventario(id_producto,fecha);

CREATE INDEX idx_ventas_documento ON ventas(tipo_documento, fecha);
CREATE INDEX idx_ventas_pago ON ventas(metodo_pago, fecha);
