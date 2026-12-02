# Manual de solución v2 · ej06 Clínica Veterinaria PataVerde

DSY1102 · EA3 · JavaFX + MySQL con patrón DAO · **4 fases (0 a 3), 19 pasos**

> Versión 2: manual escrito directamente en el orden de trabajo de la tutoría: un paso = una unidad pequeña de trabajo, que compila y se puede comprobar. Mismo orden de fases y pasos que `ej03-capacitacion/MANUAL_v2.md`; cambia el contenido (tablas, columnas, constructores). Código de la rama `ej06-pataverde_solucion`; proyecto de partida en `ej06-pataverde_practice`.

## Mapa de fases y pasos

| Fase | Pasos |
|---|---|
| **0 · Punto de partida** | 0.1 Ejecutar el script · 0.2 Conectar IntelliJ a MySQL · 0.3 Reconocer el proyecto |
| **1 · Configuración, conexión e integración** | 1.1 Dependencia en el pom · 1.2 Datos de `ConexionBD` · 1.3 Probar la conexión · 1.4 Esqueleto de `MascotaDAOMySQL` · 1.5 Asignar el DAO en `MainController` · 1.6 Verificación |
| **2 · Lectura e inserción** | 2.1 Constantes (tipos, select, insert, update, delete) · 2.2 Imports · 2.3 `asignarParametros` · 2.4 `insertar` · 2.5 `crearMascota` · 2.6 `obtenerTodos` · 2.7 Verificación |
| **3 · Actualización y eliminación** | 3.1 `actualizar` · 3.2 `eliminar` · 3.3 Verificación final |

Por qué `insertar` va antes que `obtenerTodos`: con la tabla vacía no hay nada que leer; insertando primero ya hay datos para probar la lectura.

Diferencia con ej03: aquí los constructores de `Perro` y `Gato` reciben **todos** sus datos (no hay un método `marcar...` aparte). Lo único que falta al leer una fila es el `id`.

---

## Fase 0 · Punto de partida

### 0.1 Ejecutar el script
- Ejecutar completo `scripts/pataverde_mysql.sql` (crea la base `pataverde`, `tipo_mascota` y `mascota`). No modificarlo. El de Oracle (`pataverde_oracle*.sql`) no se usa.
- En IntelliJ: clic derecho al script → *Attach Data Source* → `@localhost`; luego `Ctrl+A` y `Ctrl+Enter`. Ejecutar consultas requiere IntelliJ Ultimate (licencia de estudiante activada en *Help → Register*). Alternativa: MySQL Workbench.
- Tablas: `tipo_mascota` (1 = Perro, 2 = Gato) y `mascota`, una sola tabla para ambos tipos. `raza`, `vacunado` y `disponible_adopcion` son solo de perros; `vive_exterior` es solo de gatos. Las columnas del otro tipo quedan en `NULL`.
- La tabla tiene dos `CHECK`: `edad` entre 0 y 30 y `peso` mayor que 0.

### 0.2 Conectar IntelliJ a MySQL
- Panel Database → nueva fuente MySQL: host `localhost`, puerto `3306`, usuario `root`, clave `root`, base vacía (la crea el script).
- Marcar el schema `pataverde` en el selector «N of M» y refrescar.
- Esta conexión es solo del IDE; la de la aplicación está en `ConexionBD`.

### 0.3 Reconocer el proyecto
Los puntos a completar están marcados con el comentario `EP3`. El archivo `LEEME.txt` describe el modelo y las operaciones.

| Archivo | Qué se hace |
|---|---|
| `pom.xml` | Agregar el conector JDBC |
| `conexion/ConexionBD.java` | Completar datos de conexión |
| `dao/MascotaDAOMySQL.java` | **Crear** |
| `controller/MainController.java` | Cambiar una línea + import |
| Modelo, `MascotaDAO`, `PersistenciaException`, `Launcher`, `App`, vista, scripts | No modificar |

---

## Fase 1 · Configuración, conexión e integración

### 1.1 Dependencia en el pom
Bajo el comentario `EP3` del `pom.xml`; **guardar** el archivo y recargar Maven (panel Maven → Reload All).
```xml
<dependency>
    <groupId>com.mysql</groupId>
    <artifactId>mysql-connector-j</artifactId>
    <version>9.1.0</version>
</dependency>
```
Verificar: `Maven: com.mysql:mysql-connector-j:9.1.0` aparece en *External Libraries*.

### 1.2 Datos de `ConexionBD`
```java
private static final String URL = "jdbc:mysql://localhost:3306/pataverde";
private static final String USUARIO = "root";
private static final String CLAVE = "root";
```
Ninguna otra clase puede tener estos datos. El prefijo es `jdbc:` (no `jbdc`).

### 1.3 Probar la conexión
Agregar al final de la clase y ejecutarlo:
```java
public static void main(String[] args) {
    try (Connection conexion = getConnection()) {
        System.out.println("Conexión OK: " + conexion.getMetaData().getURL());
    } catch (SQLException e) {
        System.out.println("Error de conexión: " + e.getMessage());
    }
}
```
Verificar: `Conexión OK: jdbc:mysql://localhost:3306/pataverde`. Si sale *No suitable driver*, revisar el prefijo `jdbc:` y que el `-classpath` incluya `mysql-connector-j`.

### 1.4 Esqueleto de `MascotaDAOMySQL`
Crear `dao/MascotaDAOMySQL.java`. Cada método lanza la excepción (no vacío): así queda visible qué falta y la clase compila.
```java
public class MascotaDAOMySQL implements MascotaDAO {

    @Override
    public List<Mascota> obtenerTodos() throws PersistenciaException {
        throw new PersistenciaException("Operación no implementada");
    }
    @Override
    public void insertar(Mascota mascota) throws PersistenciaException {
        throw new PersistenciaException("Operación no implementada");
    }
    @Override
    public void actualizar(Mascota mascota) throws PersistenciaException {
        throw new PersistenciaException("Operación no implementada");
    }
    @Override
    public void eliminar(int id) throws PersistenciaException {
        throw new PersistenciaException("Operación no implementada");
    }
}
```
Imports de este paso: `cl.duoc.pataverde.model.Mascota` y `java.util.List`.

### 1.5 Asignar el DAO en `MainController`
En la línea marcada `EP3` (única línea permitida, más el import):
```java
private final MascotaDAO dao = new MascotaDAOMySQL();
```
```java
import cl.duoc.pataverde.dao.MascotaDAOMySQL;
```

### 1.6 Verificación de la fase
Ejecutar `Launcher`: el área de mensajes dice «Error al leer la información: Operación no implementada». Si dice «Aún no hay una implementación…», `dao` sigue en `null`; si no hay error y la tabla sale vacía, los métodos quedaron vacíos o con `return` en vez de `throw`.

---

## Fase 2 · Lectura e inserción

### 2.1 Constantes
Todo el SQL va en constantes. El `+` solo parte el texto: conservar el espacio al final de cada trozo y no dejar comas de más antes del `WHERE`.
```java
private static final int TIPO_PERRO = 1;
private static final int TIPO_GATO = 2;

private static final String SQL_SELECT =
        "SELECT id, id_tipo, nombre, edad, peso, raza, vacunado, disponible_adopcion, "
        + "vive_exterior FROM mascota ORDER BY id";

private static final String SQL_INSERT =
        "INSERT INTO mascota (id_tipo, nombre, edad, peso, raza, vacunado, "
        + "disponible_adopcion, vive_exterior) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

private static final String SQL_UPDATE =
        "UPDATE mascota SET id_tipo = ?, nombre = ?, edad = ?, peso = ?, raza = ?, "
        + "vacunado = ?, disponible_adopcion = ?, vive_exterior = ? "
        + "WHERE id = ?";

private static final String SQL_DELETE = "DELETE FROM mascota WHERE id = ?";
```
`id` no va en el INSERT (AUTO_INCREMENT). El UPDATE usa las mismas 8 columnas que el INSERT, en el mismo orden, y el `?` 9 es el `id`.

### 2.2 Imports
```java
import cl.duoc.pataverde.conexion.ConexionBD;
import cl.duoc.pataverde.model.Gato;
import cl.duoc.pataverde.model.Mascota;
import cl.duoc.pataverde.model.Perro;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
```
Los de `java.sql`, siempre de `java.sql`. Atajo: `Alt+Enter` → *Import class*.

### 2.3 `asignarParametros`
Mapa de parámetros (posición del `?`): 1 `id_tipo` · 2 `nombre` · 3 `edad` · 4 `peso` · 5 `raza` · 6 `vacunado` · 7 `disponible_adopcion` · 8 `vive_exterior`.
```java
private void asignarParametros(PreparedStatement ps, Mascota mascota) throws SQLException {
    ps.setString(2, mascota.getNombre());
    ps.setInt(3, mascota.getEdad());
    ps.setDouble(4, mascota.getPeso());
    if (mascota instanceof Perro perro) {
        ps.setInt(1, TIPO_PERRO);
        ps.setString(5, perro.getRaza());
        ps.setBoolean(6, perro.isVacunado());
        ps.setBoolean(7, perro.isDisponibleAdopcion());
        ps.setNull(8, Types.BOOLEAN);
    } else if (mascota instanceof Gato gato) {
        ps.setInt(1, TIPO_GATO);
        ps.setNull(5, Types.VARCHAR);
        ps.setNull(6, Types.BOOLEAN);
        ps.setNull(7, Types.BOOLEAN);
        ps.setBoolean(8, gato.isViveExterior());
    }
}
```
Las columnas del otro tipo van con `setNull`, no con 0 ni `false`. Los datos comunes (nombre, edad, peso) se asignan antes del `if`, porque son iguales para los dos tipos.

### 2.4 `insertar`
```java
@Override
public void insertar(Mascota mascota) throws PersistenciaException {
    try (Connection conexion = ConexionBD.getConnection();
         PreparedStatement ps = conexion.prepareStatement(SQL_INSERT)) {
        asignarParametros(ps, mascota);
        ps.executeUpdate();
    } catch (SQLException e) {
        throw new PersistenciaException("No se pudo insertar la mascota " + mascota.getNombre() + ".", e);
    }
}
```
Pasar siempre `e` como causa. Mientras `obtenerTodos` siga en `throw`, al registrar la ventana dirá «registrado correctamente» pero la tabla quedará vacía; comprobar el insert en el panel Database (`mascota` → Data).

### 2.5 `crearMascota`
Convierte una fila del `ResultSet` en el objeto de su tipo. Los constructores reciben todos los datos de la mascota, pero no el `id`: se asigna después con `setId`.
```java
private Mascota crearMascota(ResultSet rs) throws SQLException {
    Mascota mascota;
    if (rs.getInt("id_tipo") == TIPO_PERRO) {
        mascota = new Perro(
                rs.getString("nombre"),
                rs.getInt("edad"),
                rs.getDouble("peso"),
                rs.getString("raza"),
                rs.getBoolean("vacunado"),
                rs.getBoolean("disponible_adopcion"));
    } else {
        mascota = new Gato(
                rs.getString("nombre"),
                rs.getInt("edad"),
                rs.getDouble("peso"),
                rs.getBoolean("vive_exterior"));
    }
    mascota.setId(rs.getInt("id"));
    return mascota;
}
```
El orden de los argumentos es el del constructor, no el de las columnas de la tabla.

### 2.6 `obtenerTodos`
```java
@Override
public List<Mascota> obtenerTodos() throws PersistenciaException {
    List<Mascota> mascotas = new ArrayList<>();
    try (Connection conexion = ConexionBD.getConnection();
         PreparedStatement ps = conexion.prepareStatement(SQL_SELECT);
         ResultSet rs = ps.executeQuery()) {
        while (rs.next()) {
            mascotas.add(crearMascota(rs));
        }
    } catch (SQLException e) {
        throw new PersistenciaException("No se pudieron obtener las mascotas de la base de datos.", e);
    }
    return mascotas;
}
```
Con la tabla vacía devuelve una lista vacía: no es un error.

### 2.7 Verificación de la fase
Registrar Max (perro, 3 años, 15.5 kg, Labrador, vacunado, adopción sí → $15.000) y Luna (gato, 4 años, 5.1 kg, exterior sí → $13.800). Cerrar y reabrir: siguen ahí. En la base: Max con `id_tipo = 1` y `vive_exterior = NULL`; Luna con `id_tipo = 2` y `raza`, `vacunado` y `disponible_adopcion` en `NULL`.

---

## Fase 3 · Actualización y eliminación

### 3.1 `actualizar`
Reutiliza `asignarParametros` (?1 a ?8) y agrega el `id` en el ?9. Además comprueba cuántas filas cambiaron.
```java
@Override
public void actualizar(Mascota mascota) throws PersistenciaException {
    int filas;
    try (Connection conexion = ConexionBD.getConnection();
         PreparedStatement ps = conexion.prepareStatement(SQL_UPDATE)) {
        asignarParametros(ps, mascota);
        ps.setInt(9, mascota.getId());
        filas = ps.executeUpdate();
    } catch (SQLException e) {
        throw new PersistenciaException("No se pudo actualizar la mascota " + mascota.getNombre() + ".", e);
    }
    if (filas == 0) {
        throw new PersistenciaException("No se pudo actualizar: no existe la mascota con id " + mascota.getId() + ".");
    }
}
```
El controlador pone el `id` en la mascota antes de llamar (`setId` con el de la fila en edición); por eso `crearMascota` debe asignarlo al leer.

### 3.2 `eliminar`
```java
@Override
public void eliminar(int id) throws PersistenciaException {
    int filas;
    try (Connection conexion = ConexionBD.getConnection();
         PreparedStatement ps = conexion.prepareStatement(SQL_DELETE)) {
        ps.setInt(1, id);
        filas = ps.executeUpdate();
    } catch (SQLException e) {
        throw new PersistenciaException("No se pudo eliminar la mascota con id " + id + ".", e);
    }
    if (filas == 0) {
        throw new PersistenciaException("No se pudo eliminar: no existe la mascota con id " + id + ".");
    }
}
```
`executeUpdate()` devuelve las filas afectadas: 0 significa que el `id` no existe. Se informa con `PersistenciaException`, fuera del `try` porque no es una `SQLException`.

### 3.3 Verificación final
- [ ] Registrar los cuatro animales del enunciado: Max perro (15.5 kg, Labrador, vacunado, adopción sí) $15.000; Rex perro (8.0 kg, Beagle, sin vacuna, adopción no) $19.500; Max gato (4.2 kg, interior) $12.000; Luna gato (5.1 kg, exterior) $13.800.
- [ ] Editar a Rex marcando vacunado: pasa a $15.000.
- [ ] Cerrar y reabrir: los mismos cuatro animales, con Rex vacunado.
- [ ] Eliminar a Luna; al reabrir no aparece.
- [ ] Revisar `mascota` en la base: coincide con la ventana, incluidos los `NULL` del otro tipo.
- [ ] Sin MySQL encendido: el área de mensajes informa el problema; la app no se cierra ni imprime errores por consola.

---

## Anexo · Mapa rápido de errores

| Síntoma | Causa probable | Qué hacer |
|---|---|---|
| `No suitable driver found for jbdc:...` | Prefijo mal escrito (`jbdc`) o conector fuera del classpath | Usar `jdbc:`; guardar el pom y recargar Maven; revisar `-classpath` |
| Ejecutar SQL bloqueado en IntelliJ | Licencia Ultimate sin activar | *Help → Register*; o usar Workbench |
| `Communications link failure` | MySQL apagado o puerto distinto | Encender MySQL; revisar la URL |
| `Access denied for user` | Usuario o clave incorrectos | Corregir `USUARIO` y `CLAVE` |
| `Unknown database 'pataverde'` | Script no ejecutado | Ejecutarlo (0.1) |
| `You have an error in your SQL syntax` | Coma de más o espacio faltante al partir el SQL con `+` | Leer el SQL ya unido; revisar `SQL_UPDATE` |
| `Check constraint ... is violated` | Parámetros en otro orden, o edad/peso fuera de rango | Revisar el mapa de parámetros (2.3) |
| Sin error y tabla vacía en 1.6 | Métodos vacíos o con `return` en vez de `throw` | Dejar el `throw` en el esqueleto (1.4) |
| Registra bien pero la tabla queda vacía | `obtenerTodos` sigue en `throw` | Hacer 2.6 |
| Editar o eliminar no hace nada o dice «no existe» | Falta `setId` al leer | Asignar el `id` en `crearMascota` (2.5) |
| Un perro o un gato sale con datos del otro tipo | Columnas leídas en otro orden en el constructor | Revisar el orden de argumentos en `crearMascota` (2.5) |
