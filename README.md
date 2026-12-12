# AseoMayorista Management System

Aplicación de escritorio para administrar un negocio mayorista de artículos de aseo.

## Estado de esta entrega

Esta versión consolida la navegación por roles, el módulo de ventas, la persistencia transaccional del inventario y la migración de la tabla `ventas`. Los archivos Java y FXML principales incluyen comentarios en español y están ordenados para facilitar su mantenimiento.

**Importante:** es una versión preparada para instalación y pruebas de aceptación. No debe considerarse todavía un sistema tributario o de pagos electrónicos certificado. La emisión de DTE ante el SII, la firma electrónica, los folios CAF, la impresión tributaria y la autorización de tarjetas requieren integraciones y certificaciones externas que no están incluidas.

## Tecnologías

- Java 21.
- JavaFX 21 y FXML.
- Maven.
- MySQL 8 o superior.
- JDBC.
- Arquitectura por capas: Controller, Service, Repository, DAO y Model.

## Requisitos previos

1. JDK 21.
2. Maven 3.9 o superior.
3. MySQL 8 o superior.
4. IntelliJ IDEA u otro IDE compatible con Maven.

## Instalación en un equipo nuevo

1. Crear la base de datos ejecutando `database/schema.sql` desde MySQL o phpMyAdmin.
2. Configurar las variables de entorno de conexión descritas más abajo.
3. Abrir la carpeta que contiene `pom.xml` como proyecto Maven.
4. Ejecutar `mvn clean javafx:run`.

No ejecute la migración en una base de datos recién creada con `schema.sql`.

## Actualización de una instalación existente

1. Realizar un respaldo de la base de datos.
2. Seleccionar la base `aseomayorista_db`.
3. Ejecutar `database/migration_ventas_documentos.sql`.
4. La migración agrega las columnas faltantes, modifica las existentes y crea los índices únicamente si no existen.
5. Reiniciar la aplicación.

La migración conserva los registros existentes. Los valores históricos de documento y estado SII reciben valores predeterminados; revise esos registros antes de utilizarlos para informes contables o tributarios.

## Configuración de conexión MySQL

La aplicación lee estas variables de entorno:

| Variable | Valor de ejemplo |
|---|---|
| `ASEO_DB_URL` | `jdbc:mysql://localhost:3306/aseomayorista_db?useSSL=false&serverTimezone=America/Santiago&allowPublicKeyRetrieval=true` |
| `ASEO_DB_USER` | Usuario MySQL dedicado para la aplicación |
| `ASEO_DB_PASSWORD` | Contraseña segura del usuario MySQL |

En desarrollo, si no se definen las variables, se utiliza `root` sin contraseña. **No utilice ese valor predeterminado en producción.** Cree un usuario MySQL exclusivo, limite sus permisos a la base de datos `aseomayorista_db` y configure una contraseña robusta.

## Primer ingreso

Si la tabla `usuarios` está vacía, la aplicación puede crear el administrador inicial según el flujo implementado en el servicio de autenticación:

- Usuario: `admin`.
- Contraseña inicial: `Admin123!`.

Cambie la contraseña inicial inmediatamente. Las contraseñas se almacenan mediante PBKDF2 y no en texto plano.

## Roles y permisos

| Módulo | ADMIN | VENDEDOR | BODEGA |
|---|:---:|:---:|:---:|
| Productos | Sí | Sí | Sí |
| Categorías | Sí | No | Sí |
| Proveedores | Sí | No | Sí |
| Clientes | Sí | Sí | No |
| Inventario | Sí | No | Sí |
| Compras | Sí | No | Sí |
| Ventas | Sí | Sí | No |
| Reportes | Sí | Sí | Sí |
| Usuarios | Sí | No | No |

Las opciones sin privilegios quedan deshabilitadas en el menú y el controlador vuelve a validar el rol antes de abrir el módulo.

## Módulo de ventas

1. Ingresar con un usuario `ADMIN` o `VENDEDOR`.
2. Abrir **Ventas**.
3. Seleccionar `BOLETA` o `FACTURA`.
4. Para `FACTURA`, seleccionar un cliente registrado con RUT. La boleta permite venta de mostrador.
5. Seleccionar `EFECTIVO` o `TARJETA`.
6. Agregar productos y cantidades al detalle.
7. Confirmar la venta.

El DAO valida nuevamente precio y stock dentro de una transacción SQL, bloquea los productos, registra cabecera y detalle, descuenta inventario y registra el movimiento de salida. Si una operación falla, se revierte la transacción completa.

Los precios se consideran IVA incluido al 19%. El sistema calcula neto e IVA como referencia interna; confirme el criterio tributario y el redondeo con su contador antes de utilizar los reportes para fines contables.

### Apertura de la vista Ventas

El controlador del panel principal ahora muestra el detalle técnico expandible cuando una vista no puede cargarse y escribe la traza completa en la consola de ejecución. La carga del catálogo de ventas no bloquea la apertura de la vista si MySQL está desconectado: el mensaje queda visible y permite reintentar mediante **Actualizar catálogo**.

Si vuelve a aparecer un error de carga FXML, copie el contenido de **Detalles** y revise la consola de IntelliJ; esa información identifica la clase, línea o recurso que está fallando.

## SII y pagos electrónicos: alcance real

- `BOLETA` y `FACTURA` son tipos internos de registro, no documentos tributarios electrónicos válidos.
- `estado_sii` queda en `PENDIENTE` y `folio_sii` queda vacío.
- No se genera XML DTE, no se firma, no se envía al SII y no se administran folios CAF.
- `TARJETA` registra el medio de pago seleccionado, pero no procesa un cobro ni obtiene autorización bancaria.
- Para producción tributaria se requiere desarrollar y certificar la integración DTE correspondiente.
- Para pagos se requiere integrar un proveedor/adquirente, manejar sus credenciales de forma segura y probar reversas, conciliación y estados de pago.

## Verificación antes de producción

- [ ] Ejecutar `mvn clean test` y `mvn clean package` en el equipo de despliegue.
- [ ] Probar inicio de sesión y permisos con los tres roles.
- [ ] Probar apertura de cada vista con MySQL activo y desconectado.
- [ ] Probar ventas con stock suficiente e insuficiente.
- [ ] Confirmar que una venta fallida no descuenta stock ni deja detalles parciales.
- [ ] Respaldar y probar restauración de la base de datos.
- [ ] Configurar usuario MySQL de mínimos privilegios y credenciales seguras.
- [ ] Ejecutar pruebas tributarias y de pagos con los proveedores correspondientes.

## Estructura del proyecto

- `config`: conexión a base de datos.
- `controller`: controladores JavaFX.
- `dao`: contratos de acceso a datos.
- `dao/impl`: implementaciones JDBC/MySQL.
- `model`: modelos y entidades.
- `repository`: repositorios.
- `service`: reglas de negocio y validaciones.
- `security`: utilidades de seguridad de contraseñas.
- `resources/fxml`: vistas.
- `resources/css`: estilos.
- `database`: esquema inicial y migraciones SQL.
