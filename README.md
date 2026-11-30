# Ruta Austral Excursiones · EA3

Aplicación de escritorio JavaFX que registra, edita y elimina excursiones (trekking y kayak) y las guarda en una base de datos MySQL mediante el patrón DAO.

## Integrantes

| Integrante | Nombre | Ramas desarrolladas |
|---|---|---|
| Integrante 1 | _(nombre completo)_ | `feature/lectura-insercion`, `feature/integracion` |
| Integrante 2 | _(nombre completo)_ | `feature/conexion`, `feature/actualizacion-eliminacion` |

## Motor de base de datos

MySQL 8, con el conector `com.mysql:mysql-connector-j` (declarado en el `pom.xml`).

## Crear la base de datos

1. Abrir el cliente de MySQL (MySQL Workbench o la consola `mysql`).
2. Ejecutar el script `scripts/excursiones_mysql.sql`. Crea la base `excursiones`, las tablas `tipo_excursion` y `excursion`, y los tipos 1 = Trekking y 2 = Kayak.
3. Revisar en `src/main/java/cl/duoc/excursiones/conexion/ConexionBD.java` que la URL, el usuario y la clave correspondan al MySQL del equipo.

## Ejecutar la aplicación

- Desde el IDE: ejecutar la clase `cl.duoc.excursiones.Launcher`.
- Desde la terminal: `mvn javafx:run`.
- Para comprobar solo la conexión: ejecutar la clase `ConexionBD` (imprime «Conexión OK»).

## Estructura de la solución

- `conexion/ConexionBD`: datos de conexión y apertura de conexiones.
- `dao/ExcursionDAOMySQL`: implementación de `ExcursionDAO` con SQL parametrizado (obtener todas, insertar, actualizar y eliminar).
- `controller/MainController`: usa `ExcursionDAOMySQL` mediante la interfaz `ExcursionDAO`.
