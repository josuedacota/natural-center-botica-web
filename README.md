#  Natural Center + Botica

Aplicación web para la **exhibición y venta virtual de productos de medicina natural** de Natural Center + Botica, con sucursales en **Andalucía** y **Bugalagrande** (Valle del Cauca).

Proyecto final de la asignatura **Desarrollo de Software I** — Facultad de Ingeniería, 2026.

**Equipo:** 
- Arroyave Isabella - 2459623
- Cocoma Tascon Josue David - 2477087
- Montaño Vergara Juan Diego - 2477334
- Palomino Murcia Kevin Santiago - 2477200
- Polania Navarro Juan Manuel- 2477452


---

## Descripción

El negocio atiende en sus locales y a domicilio, pero no tiene un catálogo digital propio: los precios y la disponibilidad se consultan por mensajería. Este prototipo permite que el cliente consulte un catálogo actualizado, vea precio, descuento y existencias por sucursal, y realice pedidos en línea; y que el administrador mantenga el catálogo vigente.

- **Desactivar existencias por sucursal (requerimiento 26):** al editar un producto, el administrador puede desmarcar "Registro activo" en una sucursal. Ese registro deja de contarse en el stock, el catálogo y los PDF, y no se puede comprar en esa sucursal. Se reactiva con la misma casilla.

## Funcionalidades

**Cliente**
- Catálogo con búsqueda por nombre y filtro por categoría.
- Detalle del producto: descripción, presentación, precio, descuento y existencias por sucursal.
- Carrito de compras.
- Registro e inicio de sesión.
- Confirmación de pedido (recoger en sucursal o a domicilio) y consulta de "Mis pedidos".

- Mi perfil: teléfono, dirección, barrio, municipio y contraseña (la dirección se usa al pedir a domicilio).
- **Carrito y pago:** se puede cambiar la cantidad de cada producto (0 lo quita). Al confirmar se elige el **método de pago**: efectivo, transferencia o tarjeta. Es solo el registro de cómo pagará el cliente (se cobra en la sucursal o en la entrega); el pago en línea con pasarela (HU-27) sigue fuera del alcance. El método se ve en "Mis pedidos" y en los pedidos del administrador y del vendedor.
- **Favoritos** (HU-29): el corazón ♡ de cada producto (catálogo y detalle) lo guarda en "♥ Favoritos". Quien no ha iniciado sesión va al login. Los favoritos de un producto oculto no se muestran, pero se conservan y reaparecen si se reactiva.
- **Imágenes** (HU-20): cada producto muestra su imagen (URL o ruta del proyecto) y, si no tiene o la URL falla, el emoji de su categoría. Los 8 productos de ejemplo traen imágenes en `img/productos/`.
- **Uso desde el celular** (HU-22): menú desplegable ☰, tarjetas de dos columnas, tablas del carrito, de pedidos y del administrador convertidas en tarjetas, y campos y botones de tamaño táctil.

**Vendedor** (pertenece a una sucursal)
- Revisa los pedidos **de su sucursal**, los despacha (LISTO / ENTREGADO) y los cancela (al cancelar, las unidades vuelven al inventario).
- Ve las ventas de su sucursal (mismo reporte del administrador, limitado a la suya).
- Consulta el inventario de **todas** las sucursales, solo lectura. No puede modificar el stock: eso es del administrador.

**Administrador**
- Crear y editar productos (HU-17 y HU-18): nombre, descripción, presentación, precio, categoría e imagen opcional, con vista previa de la imagen. Si el formulario tiene un error se vuelve a mostrar con lo escrito.
- Gestionar el stock de cada sucursal (HU-19): un campo por sucursal en el mismo formulario; el producto y todo su stock se guardan en **una sola transacción**. La tabla muestra el stock de cada sucursal.
- Imagen del producto: se arrastra una imagen al recuadro o se hace clic para elegirla (JPG, PNG, WEBP o GIF, máx. 5 MB). También se puede pegar una URL. Los archivos se guardan fuera de la aplicación, en `~/natural-center-uploads` o en la carpeta de la variable `UPLOAD_DIR`, para que no se pierdan al redesplegar.
- "Eliminar" oculta el producto del catálogo sin borrar el historial de pedidos; se puede reactivar (HU-16). Pide confirmación al ocultar y avisa el resultado.
- Descuentos con porcentaje y fechas de inicio y fin.
- Pedidos de todas las sucursales y cambio de estado (PENDIENTE, LISTO, ENTREGADO, CANCELADO). Cancelar devuelve las unidades al inventario.
- **Usuarios:** buscar por número, nombre o correo; crear administradores y vendedores; modificarlos (incluida una contraseña nueva opcional); activar o desactivar cuentas. No puede cambiar su propio rol ni desactivarse.
- **Clientes:** listado, búsqueda por número, nombre o correo, edición de datos (nombre, teléfono, dirección, barrio, municipio) y activar o desactivar. El vendedor puede consultarlos (solo lectura).
- **Sucursales y categorías:** crear, modificar, buscar y activar o desactivar. Una categoría con productos activos y una sucursal con vendedores activos o pedidos pendientes/listos no se pueden desactivar.
- **Búsqueda por número o nombre** también en productos, descuentos y pedidos.
- **Reportes de ventas** (HU-25): ventas por sucursal y 5 productos más vendidos, con rango de fechas opcional. No cuenta pedidos cancelados.
- **Consultas y estadísticas** (`/admin/consultas`, y `/vendedor/consultas` limitada a su sucursal): 10 consultas con filtro de fechas (productos más vendidos, ventas por sucursal, por categoría y por mes, clientes que más compran, productos con pocas existencias, pedidos por estado y por tipo de entrega, productos con descuento vigente y pedidos de un cliente) y 3 gráficos en pantalla (barras, circular y líneas) hechos con Chart.js, incluido dentro del proyecto (`js/chart.umd.js`).
- **PDF** (`/pdf/...`): comprobante de pedido (cliente dueño, vendedor de la sucursal o admin), listado de productos y reporte de ventas (admin y vendedor). Se generan con una clase propia (`Pdf.java`), sin librerías externas.
- **Correo con PDF:** al confirmar un pedido se envía el comprobante al correo del cliente, y el admin o el vendedor pueden enviar el reporte de ventas a un correo. Se configura solo con variables de entorno (ver más abajo); si no se configuran, el sistema funciona igual y simplemente no envía correos.

**Reglas de negocio**
- Al confirmar un pedido se valida y descuenta el inventario de la sucursal elegida en **una sola transacción**: si falta stock, no se guarda nada.
- `/admin/*` solo para `ADMIN`; `/vendedor/*` solo para `VENDEDOR`; `/pedido` y `/perfil` requieren sesión iniciada.
- Si un producto del carrito se oculta o deja de existir, se quita del carrito y se avisa al cliente.
- Los pedidos guardan el precio y el % de descuento del momento de la compra.

## Tecnologías

| Capa | Tecnología |
|---|---|
| Lenguaje | Java 17 |
| Backend | Servlets y JSP (Jakarta EE 10), JSTL |
| Frontend | HTML y CSS |
| Base de datos | PostgreSQL (JDBC) |
| Construcción | Maven (empaquetado `.war`) |
| Servidor | Apache Tomcat 10.1 |

> Tomcat debe ser la versión **10.1** (la 9 no funciona, el proyecto usa `jakarta.*`).

## Estructura del proyecto

```
natural-center/
├── pom.xml
├── sql/
│   ├── schema.sql              # instalación nueva: tablas + datos de ejemplo
│   ├── migracion_v2.sql        # actualiza una base vieja SIN borrar datos
│   ├── migracion_v3.sql        # agrega favoritos (HU-29) e imágenes de ejemplo (HU-20) SIN borrar datos
│   ├── migracion_v4.sql        # agrega el método de pago del pedido SIN borrar datos
│   ├── datos_demo.sql          # OPCIONAL: 8 pedidos de ejemplo para ver Pedidos y Reportes con datos
│   └── migracion_estado.sql    # solo los estados del pedido (ya va dentro de migracion_v2)
└── src/main/
    ├── java/com/naturalcenter/
    │   ├── Db.java             # conexión y utilidades JDBC
    │   ├── AuthFilter.java     # codificación UTF-8 y control de acceso
    │   ├── AuthServlet.java    # login, registro y logout
    │   ├── CatalogoServlet.java# catálogo y detalle de producto
    │   ├── CarritoServlet.java # carrito (en sesión)
    │   ├── FavoritoServlet.java# productos favoritos (HU-29)
    │   ├── PedidoServlet.java  # confirmación y listado de pedidos
    │   ├── PerfilServlet.java  # mi perfil (HU-24)
    │   ├── AdminServlet.java   # CRUD de productos y stock
    │   ├── AdminPedidosServlet.java    # pedidos y estados: admin y vendedor (HU-21)
    │   ├── AdminDescuentosServlet.java # descuentos con fechas
    │   ├── AdminUsuariosServlet.java   # usuarios: buscar, crear, modificar, activar/desactivar
    │   ├── AdminSucursalesServlet.java # sucursales (CRUD)
    │   ├── AdminCategoriasServlet.java # categorías (CRUD)
    │   ├── ClientesServlet.java        # clientes (admin: CRUD; vendedor: consulta)
    │   ├── ConsultasServlet.java       # 10 consultas y 3 gráficos
    │   ├── PdfServlet.java             # descarga de PDF
    │   ├── PdfInformes.java            # arma el comprobante, el listado y el reporte
    │   ├── Pdf.java                    # generador de PDF sin librerías
    │   ├── Correo.java                 # envío por SMTP con PDF adjunto
    │   ├── EnviarReporteServlet.java   # enviar el reporte de ventas por correo
    │   ├── Json.java                   # datos para los gráficos
    │   ├── dao/                        # acceso a datos (patrón DAO) de las partes nuevas
    │   │   ├── ConsultaDao.java, SucursalDao.java, CategoriaDao.java, ClienteDao.java, UsuarioDao.java
    │   ├── VendedorStockServlet.java   # consulta de stock (solo lectura) para el vendedor
    │   └── ReportesServlet.java        # reporte de ventas (HU-25)
    └── webapp/
        ├── index.jsp
        ├── css/style.css
        ├── img/                # logos de Natural Center y Botica
        ├── img/productos/      # imágenes de ejemplo de los 8 productos
        ├── fonts/              # tipografía Fraunces (licencia OFL incluida)
        └── WEB-INF/
            ├── web.xml
            └── jsp/            # vistas (catálogo, carrito, admin, etc.)
```

## Modelo de datos

Diez tablas: `sucursal`, `usuario`, `cliente`, `categoria`, `producto`, `inventario`, `descuento`, `pedido`, `detalle_pedido` y `favorito` (usuario + producto, llave primaria compuesta). Nada se borra: las tablas llevan `activo`; `favorito` es la excepción, porque quitar un favorito sí elimina la fila.

## Requisitos previos

- JDK 17 o superior
- Maven 3.9+
- PostgreSQL
- Apache Tomcat 10.1

## Instalación y ejecución

### 1. Crear la base de datos

```bash
# Si ya tienes una base creada con la versión anterior, NO uses schema.sql (borra todo):
#   psql -U postgres -d natural_center -f sql/migracion_v2.sql   (si viene de antes de los descuentos)
#   psql -U postgres -d natural_center -f sql/migracion_v3.sql   (favoritos e imágenes de ejemplo)
#   psql -U postgres -d natural_center -f sql/migracion_v4.sql   (método de pago)
#   psql -U postgres -d natural_center -f sql/datos_demo.sql     (opcional: pedidos de ejemplo)
psql -U postgres -c "CREATE DATABASE natural_center ENCODING 'UTF8' TEMPLATE template0 LOCALE_PROVIDER icu ICU_LOCALE 'es-CO';"
psql -U postgres -d natural_center -f sql/schema.sql
```

> En Windows, si ves caracteres raros en la consola, ejecuta antes `set PGCLIENTENCODING=UTF8`.
> Si la creación de la base falla por `LOCALE_PROVIDER`, usa `LC_COLLATE 'C' LC_CTYPE 'C'` en su lugar.

### 2. Configurar la conexión

Por defecto la aplicación se conecta a `localhost:5432`, base `natural_center`, usuario `postgres`. Se cambia con variables de entorno:

| Variable | Valor por defecto |
|---|---|
| `DB_URL` | `jdbc:postgresql://localhost:5432/natural_center` |
| `DB_USER` | `postgres` |
| `DB_PASS` | `postgres` |

Windows (CMD): `set DB_PASS=tu_clave` · PowerShell: `$env:DB_PASS = "tu_clave"` · Linux/macOS: `export DB_PASS=tu_clave`

**Correo (opcional).** Para enviar los PDF por correo, define estas variables antes de iniciar Tomcat (con Gmail se usa una "contraseña de aplicación", nunca la clave normal; no las escribas en el código ni las subas a GitHub):

| Variable | Ejemplo |
|---|---|
| `SMTP_HOST` | `smtp.gmail.com` |
| `SMTP_PORT` | `587` (por defecto) |
| `SMTP_MODE` | `starttls`, `ssl` o `plain` (por defecto según el puerto: 587 starttls, 465 ssl) |
| `SMTP_USER` | `tu_correo@gmail.com` |
| `SMTP_PASS` | contraseña de aplicación |
| `SMTP_FROM` | opcional; por defecto igual a `SMTP_USER` |

Si `SMTP_HOST` no está definido, el sistema no envía correos y todo lo demás funciona igual.

### 3. Compilar

```bash
mvn clean package
```

Genera `target/natural-center.war`.

### 4. Desplegar en Tomcat

Windows (CMD):

```bat
set CATALINA_HOME=C:\tomcat
set DB_PASS=tu_clave
copy /y target\natural-center.war C:\tomcat\webapps\
C:\tomcat\bin\startup.bat
```

Linux/macOS:

```bash
export CATALINA_HOME=/opt/tomcat
export DB_PASS=tu_clave
cp target/natural-center.war $CATALINA_HOME/webapps/
$CATALINA_HOME/bin/startup.sh
```

Abre **http://localhost:8080/natural-center/**

### Redesplegar después de cambiar código

```bat
mvn clean package
C:\tomcat\bin\shutdown.bat
rmdir /s /q C:\tomcat\webapps\natural-center
rmdir /s /q C:\tomcat\work\Catalina\localhost\natural-center
copy /y target\natural-center.war C:\tomcat\webapps\
C:\tomcat\bin\startup.bat
```

Después recarga el navegador con `Ctrl + F5`.

## Cuentas de prueba

| Rol | Correo | Contraseña |
|---|---|---|
| Administrador | `admin@naturalcenter.co` | `admin123` |
| Vendedor Andalucía | `vendedor.andalucia@naturalcenter.co` | `vendedor123` |
| Vendedor Bugalagrande | `vendedor.bugalagrande@naturalcenter.co` | `vendedor123` |
| Cliente | `cliente@correo.com` | `cliente123` |

## Solución de problemas

| Problema | Causa probable |
|---|---|
| `CATALINA_HOME environment variable is not defined correctly` | Falta `set CATALINA_HOME=C:\tomcat` en esa terminal. |
| `relation "favorito" does not exist` | Falta ejecutar `sql/migracion_v3.sql` en la base ya creada. |
| `column "metodo_pago" does not exist` | Falta ejecutar `sql/migracion_v4.sql` en la base ya creada. |
| Error 404 | El `.war` no está en `webapps`, Tomcat no terminó de arrancar, o se usa Tomcat 9. |
| Error 500 | Contraseña de base de datos incorrecta (`DB_PASS`) o PostgreSQL apagado. Revisar `logs/` de Tomcat. |
| Tildes o emojis rotos | Versión anterior desplegada: redesplegar borrando `webapps/natural-center` y `work/Catalina/localhost/natural-center`. |
| `mvn` no se reconoce | Maven no está en el `Path`. |

## Alcance del prototipo

Este es un prototipo académico. Queda fuera de su alcance: pasarela de pagos en línea (HU-27), recuperación de contraseña (HU-26), calificaciones (HU-28) y sincronización con el sistema de punto de venta (HU-31).

**Arquitectura.** Cliente/servidor con servlets (controladores), JSP (vistas) y PostgreSQL. El patrón DAO (`com.naturalcenter.dao`) se aplicó a las partes nuevas (consultas, sucursales, categorías, clientes y usuarios); los servlets más antiguos (catálogo, carrito, pedido, productos) todavía hacen sus consultas directamente con la clase `Db`.

**Seguridad.** Las contraseñas se almacenan con SHA-256 sin sal; para un entorno real se recomienda bcrypt. Los formularios no tienen protección CSRF ni límite de intentos de inicio de sesión. Las imágenes subidas por el administrador se guardan en el computador donde corre Tomcat.
