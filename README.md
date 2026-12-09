# SIGL-SS – Módulo de Inventario (JDBC)
Evidencia GA7-220501096-AA2-EV01 – Codificación de módulos del software

## Descripción
Módulo de catálogo de productos, control de lotes y existencias en bodega,
con acceso a datos mediante JDBC sobre PostgreSQL.

## Requisitos
- JDK 17 o superior
- PostgreSQL 14 o superior
- Driver JDBC `postgresql-42.7.15.jar` (incluido en `/lib`)

## Instalación
1. Crear la base de datos: `CREATE DATABASE siglss;`
2. Ejecutar el script `sql/01_siglss_inventario_apoyo.sql`
3. Definir las credenciales como variables de entorno (no se guardan en el código):
   - Windows CMD: `set "SIGLSS_DB_USER=postgres"` y `set "SIGLSS_DB_PASS=su_clave"`
   - Mac/Linux: `export SIGLSS_DB_USER=postgres` y `export SIGLSS_DB_PASS=su_clave`

## Compilación y ejecución (Windows CMD)
```
javac -encoding UTF-8 -cp "lib/*" -d bin src\com\techsolutions\siglss\config\*.java src\com\techsolutions\siglss\modelo\*.java src\com\techsolutions\siglss\dao\*.java src\com\techsolutions\siglss\servicio\*.java src\com\techsolutions\siglss\principal\*.java
java -cp "bin;lib/*" com.techsolutions.siglss.principal.PruebaModuloInventario
```

## Arquitectura
| Paquete | Responsabilidad |
|---|---|
| `config` | Conexión JDBC |
| `modelo` | Entidades Producto, Lote, Existencia |
| `dao` | CRUD con PreparedStatement |
| `servicio` | Reglas de negocio (FEFO, saldo no negativo, lotes vencidos) |
| `principal` | Prueba CRUD de punta a punta |

## Reglas implementadas
- `codigo_interno` único por producto
- Lote identificado por (`producto_id`, `numero_lote`)
- Existencia por (`bodega_id`, `lote_id`) con `cantidad >= 0`
- Bloqueo de lotes vencidos y consulta FEFO

## Autora
Jenny Paola Galán Camelo – Ficha 3336083
Tecnólogo en Análisis y Desarrollo de Software (228118)