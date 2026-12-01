# <a id="m5"></a>Módulo 5 · Lo justo de MySQL

Ya sabes SQL por Oracle. Aquí va **solo** lo que necesitas mirar del script para escribir el DAO, y las diferencias con Oracle que te pueden confundir.

## Ejecutar el script

1. Abre MySQL Workbench (o la consola) con el usuario del laboratorio.
2. Abre `scripts/capacitacion_mysql.sql` y ejecútalo **completo** (el rayo ⚡ de Workbench, no el de «ejecutar la línea actual»).
3. Refresca el panel de esquemas: aparece la base `capacitacion`.

> ⚠️ **Atención.** El script empieza con `DROP DATABASE IF EXISTS capacitacion;`. Volver a ejecutarlo **borra todos los datos**. Sirve para partir de cero, pero no lo hagas justo antes de la verificación final.

> ❌ **Prohibido.** Modificar el script. Tu DAO se adapta al script, no al revés.

## La tabla que importa

```sql
CREATE TABLE curso (
    id                     INT           NOT NULL AUTO_INCREMENT,
    id_tipo                INT           NOT NULL,
    codigo                 VARCHAR(80)   NOT NULL,
    duracion_horas         INT           NOT NULL,
    cupo_maximo            INT           NOT NULL,
    entidad_certificadora  VARCHAR(100)  NULL,
    evaluacion_al_dia      BOOLEAN       NULL,
    diploma_emitido        BOOLEAN       NULL,
    inscritos              INT           NULL,
    ...
    CONSTRAINT fk_curso_tipo FOREIGN KEY (id_tipo)
        REFERENCES tipo_curso (id_tipo),
    CONSTRAINT ck_curso_duracion_horas
        CHECK (duracion_horas BETWEEN 4 AND 200), ...
);
```

Y el catálogo de tipos:

```sql
INSERT INTO tipo_curso (id_tipo, descripcion) VALUES (1, 'Certificado');
INSERT INTO tipo_curso (id_tipo, descripcion) VALUES (2, 'Libre');
```

## Una sola tabla para dos subclases

En Java hay dos subclases. En MySQL hay **una sola tabla** con las columnas de las dos, más `id_tipo` para saber cuál es cuál.

| Columna | Certificado | Libre |
|---|:---:|:---:|
| `id` | MySQL la genera | MySQL la genera |
| `id_tipo` | **1** | **2** |
| `codigo`, `duracion_horas`, `cupo_maximo` | con valor | con valor |
| `entidad_certificadora`, `evaluacion_al_dia`, `diploma_emitido` | con valor | **NULL** |
| `inscritos` | **NULL** | con valor |

> 💡 **Idea clave.** Cada fila llena **solo las columnas de su tipo**. Las del otro tipo quedan en `NULL`. Esto define cómo escribes `insertar` (con `setNull`) y cómo lees (con `id_tipo` decides qué subclase crear).

## Lo que debes anotar del script antes de programar

Con el script abierto, anota en una hoja:

1. **Nombre exacto de la tabla** (`curso`).
2. **Nombre exacto de cada columna**, en orden. Un nombre mal escrito produce `Unknown column`.
3. **Qué columnas son de qué tipo** (la tabla de arriba).
4. **Los valores de `id_tipo`** (1 y 2) y a qué subclase corresponde cada uno.
5. **Qué columna es `AUTO_INCREMENT`** (no va en el `INSERT`).

> ✅ **Verificación.** Con esas cinco cosas anotadas puedes escribir los cuatro SQL sin volver a mirar el script.

## Diferencias con Oracle que te pueden confundir

| Tema | Oracle (tu curso) | MySQL (la prueba) |
|---|---|---|
| Id automático | `GENERATED ... AS IDENTITY` o secuencia | `AUTO_INCREMENT` |
| Booleano | No hay; se usa `NUMBER(1)` | `BOOLEAN` existe, pero se guarda como `TINYINT(1)`: **0 o 1** |
| Texto | `VARCHAR2` | `VARCHAR` |
| Base de datos | Esquema del usuario | `CREATE DATABASE` + `USE` |

> ⚠️ **Atención.** En `SELECT * FROM curso;` los booleanos aparecen como **1** y **0**, no como `true` o `false`. Es normal. En Java se leen con `rs.getBoolean(...)`.

## Las CHECK son una segunda red

El modelo ya valida (por ejemplo, la duración entre 4 y 200). Las `CHECK` de la tabla repiten esas reglas. Si tu DAO manda los parámetros **en otro orden** (por ejemplo, el cupo en el lugar de la duración), es probable que la `CHECK` lo detecte:

```text
Check constraint 'ck_curso_duracion_horas' is violated.
```

> 💡 **Idea clave.** Si ves «Check constraint … is violated» con datos que en el formulario parecían correctos, **casi siempre** es un error en los números de los `?`.

## Verificar desde MySQL

Al final de la prueba se pide que la tabla tenga **exactamente** lo que muestra la ventana:

```sql
SELECT * FROM curso;
```

Revisa que:

- Hay tantas filas como en la ventana.
- Cada certificado tiene `id_tipo = 1` y `inscritos` en `NULL`.
- Cada libre tiene `id_tipo = 2` y las tres columnas de certificado en `NULL`.
- `diploma_emitido` coincide con la columna Diploma de la ventana.

# <a id="m6"></a>Módulo 6 · Maven y el conector

## Qué es el conector

Java trae la **API JDBC** (`java.sql.Connection`, `PreparedStatement`, etc.), pero **no** sabe hablar con MySQL por sí sola. El **conector** (o *driver*) es una biblioteca que implementa esa API para MySQL.

> 💡 **Idea clave.** Tu código usa **solo** clases de `java.sql`. El conector trabaja por debajo. Por eso, si cambias de motor, cambias el conector y la URL, no el código del DAO.

## Agregarlo al `pom.xml`

En la base hay un comentario que marca el lugar:

```xml
<!-- ==========================================================
     EA3: agrega aquí la dependencia del conector JDBC del
     motor de base de datos que utilices (MySQL u Oracle).
     ========================================================== -->
```

Justo debajo, dentro de `<dependencies>`:

```xml
<dependency>
    <groupId>com.mysql</groupId>
    <artifactId>mysql-connector-j</artifactId>
    <version>9.1.0</version>
</dependency>
```

| Etiqueta | Qué es |
|---|---|
| `groupId` | La organización que publica la biblioteca. |
| `artifactId` | El nombre de la biblioteca. |
| `version` | La versión exacta. |

> 🧠 **Para memorizar.** `com.mysql` · `mysql-connector-j` · `9.1.0`.
> Ojo: el nombre antiguo era `mysql:mysql-connector-java`. Ya no se usa.

## Recargar Maven

Después de editar el `pom.xml`, **recarga el proyecto** (en IntelliJ: el botón «Load Maven Changes» o el ícono de Maven con flechas; en NetBeans: *Reload POM*). Maven descarga el conector y lo agrega al proyecto.

> ✅ **Verificación.** En la lista de dependencias del proyecto aparece `mysql-connector-j`, y el proyecto compila.

> ⚠️ **Atención.** Si olvidas el conector, el proyecto **compila igual** (tu código solo usa `java.sql`), pero al conectar aparece:
>
> `No suitable driver found for jdbc:mysql://localhost:3306/capacitacion`
>
> Ese mensaje significa siempre: **falta el conector o la URL está mal escrita**.

## ¿Y el `Class.forName(...)`?

En apuntes antiguos se ve `Class.forName("com.mysql.cj.jdbc.Driver");` antes de conectar. Con los conectores modernos **no hace falta**: el driver se registra solo cuando está en el proyecto. No es un error ponerlo, pero no lo necesitas.

# <a id="m7"></a>Módulo 7 · JDBC desde cero

JDBC tiene muchas clases, pero en la prueba usas **solo cinco**:

| Clase | Para qué |
|---|---|
| `DriverManager` | Abre la conexión (lo usa `ConexionBD`). |
| `Connection` | La conexión abierta con MySQL. |
| `PreparedStatement` | Una sentencia SQL con `?`, lista para ejecutar. |
| `ResultSet` | Las filas que devuelve un `SELECT`. |
| `SQLException` | El error que lanza cualquiera de las anteriores. |

Más una de apoyo: `java.sql.Types`, para indicar el tipo de un `NULL`.

> 🧠 **Para memorizar.** El orden **siempre** es: **conexión → preparar → llenar `?` → ejecutar → (leer) → cerrar**.

## <a id="m7-1"></a>7.1 `Connection`: abrir la conexión

```java
Connection conexion = DriverManager.getConnection(URL, USUARIO, CLAVE);
```

### La URL, pieza por pieza

```text
jdbc:mysql://localhost:3306/capacitacion
└┬─┘ └┬──┘   └──┬────┘ └┬─┘ └────┬─────┘
 │    │         │       │        └ nombre de la base de datos
 │    │         │       └ puerto de MySQL (3306 por defecto)
 │    │         └ servidor (localhost = este mismo equipo)
 │    └ motor (elige el conector)
 └ protocolo, siempre «jdbc»
```

> ⚠️ **Atención.** El nombre de la base debe ser **igual** al del script (`CREATE DATABASE capacitacion`). Si escribes otro, el error es `Unknown database 'xxx'`.

### Probar la conexión con un `main`

Antes de escribir el DAO, conviene comprobar que la conexión funciona. Se agrega un `main` **dentro de `ConexionBD`**:

```java
public static void main(String[] args) {
    try (Connection conexion = getConnection()) {
        System.out.println("Conexión OK: " + conexion.getMetaData().getURL());
    } catch (SQLException e) {
        System.out.println("Error de conexión: " + e.getMessage());
    }
}
```

Se ejecuta `ConexionBD` como programa (clic derecho → *Run*).

> ✅ **Verificación.** La consola muestra `Conexión OK: jdbc:mysql://localhost:3306/capacitacion`.

> 💡 **Idea clave.** Este `main` es **solo una prueba**. Aquí sí se permite imprimir en la consola, porque no es parte de la aplicación. Puedes dejarlo o borrarlo antes de entregar.

## <a id="m7-2"></a>7.2 `PreparedStatement`: SQL con `?`

```java
PreparedStatement ps = conexion.prepareStatement(
        "DELETE FROM curso WHERE id = ?");
ps.setInt(1, id);
```

1. `prepareStatement(sql)` recibe el SQL con un `?` en cada lugar donde va un **valor**.
2. `setXxx(posición, valor)` llena cada `?`.
3. Las posiciones parten en **1**, no en 0. El primer `?` es el 1.

### Qué `set` usar

| Tipo en Java | Método para llenar `?` | Tipo en MySQL |
|---|---|---|
| `int` | `ps.setInt(n, valor)` | `INT` |
| `String` | `ps.setString(n, valor)` | `VARCHAR` |
| `boolean` | `ps.setBoolean(n, valor)` | `BOOLEAN` / `TINYINT(1)` |
| `double` | `ps.setDouble(n, valor)` | `DECIMAL` / `DOUBLE` |
| (nada) | `ps.setNull(n, Types.XXX)` | cualquiera, queda `NULL` |

> ⚠️ **Atención.** Cada `?` debe recibir **exactamente un** valor. Si dejas uno sin llenar:
> `No value specified for parameter 8`.
> Si usas una posición que no existe:
> `Parameter index out of range (9 > number of parameters, which is 8)`.

### Contar los `?`

Un truco para no equivocarte: escribe el SQL y **numera los `?` con lápiz**.

```text
INSERT INTO curso (id_tipo, codigo, duracion_horas, cupo_maximo,
                     ①       ②          ③              ④
  entidad_certificadora, evaluacion_al_dia, diploma_emitido, inscritos)
          ⑤                     ⑥                 ⑦             ⑧
VALUES (?, ?, ?, ?, ?, ?, ?, ?)
```

El `?` número *n* corresponde a la columna número *n* de la lista. Esa correspondencia es el **mapa de parámetros** (Módulo 9).

## <a id="m7-3"></a>7.3 Ejecutar: `executeQuery` vs `executeUpdate`

| Método | Para | Devuelve |
|---|---|---|
| `ps.executeQuery()` | `SELECT` | Un `ResultSet` con las filas |
| `ps.executeUpdate()` | `INSERT`, `UPDATE`, `DELETE` | Un `int`: **cuántas filas cambiaron** |

> 🧠 **Para memorizar.** **Query** = consultar = `SELECT`. **Update** = modificar = todo lo demás.

### El número de filas sirve

En `actualizar` y `eliminar`, el número que devuelve `executeUpdate()` dice si el `id` existía:

| Resultado | Significa |
|---|---|
| `1` | Se encontró la fila y se cambió. |
| `0` | **No existe** una fila con ese `id`. |

Por eso:

```java
if (filas == 0) {
    throw new PersistenciaException(
            "No se pudo eliminar: no existe el curso con id " + id + ".");
}
```

> ❓ **Pregúntate.** ¿`DELETE FROM curso WHERE id = 9999` lanza `SQLException` si no existe el id 9999?
>
> **No.** Para MySQL no es un error: simplemente borra 0 filas. Por eso hay que revisar el número que devuelve `executeUpdate()`.

## <a id="m7-4"></a>7.4 `ResultSet`: leer las filas

El `ResultSet` funciona como un **cursor**: parte **antes** de la primera fila.

```java
while (rs.next()) {
    // aquí el cursor está en una fila
    int id = rs.getInt("id");
    String codigo = rs.getString("codigo");
}
```

1. `rs.next()` avanza a la siguiente fila y devuelve `true` si existe, o `false` si ya no quedan.
2. Mientras el cursor está en una fila, `rs.getXxx("columna")` lee una columna de esa fila.

### Qué `get` usar

| Columna MySQL | Método | Si la columna es `NULL`, devuelve |
|---|---|---|
| `INT` | `rs.getInt("col")` | `0` |
| `VARCHAR` | `rs.getString("col")` | `null` |
| `BOOLEAN` | `rs.getBoolean("col")` | `false` |
| `DECIMAL` | `rs.getDouble("col")` | `0.0` |

> 💡 **Idea clave.** Lee **por nombre** de columna (`"codigo"`), no por número (`1`, `2`…). Es más claro y no se rompe si cambia el orden del `SELECT`.

> ⚠️ **Atención.** `getInt` devuelve `0` si la columna es `NULL`, no `null`. Por eso **no lees `inscritos` en un certificado**: daría 0, que no es un dato real. Con `id_tipo` decides primero el tipo y lees **solo las columnas de ese tipo**.

### Un `ResultSet` vacío no es un error

Si la tabla está vacía, `rs.next()` devuelve `false` la primera vez, el `while` no se ejecuta y `obtenerTodos` devuelve una **lista vacía**. La ventana muestra «No hay cursos para mostrar», **sin error**. Eso es justo lo que pide el enunciado.

## <a id="m7-5"></a>7.5 Guardar `NULL`: `setNull`

Para dejar una columna en `NULL` **no** se usa `setString(n, null)` ni `setInt(n, 0)`. Se usa:

```java
ps.setNull(8, Types.INTEGER);
```

El segundo argumento dice **de qué tipo es la columna**:

| Columna MySQL | `Types` |
|---|---|
| `INT` | `Types.INTEGER` |
| `VARCHAR` | `Types.VARCHAR` |
| `BOOLEAN` | `Types.BOOLEAN` |
| `DECIMAL` | `Types.DECIMAL` |

> ⚠️ **Atención.** `Types` es `java.sql.Types`. Hay que importarlo: `import java.sql.Types;`.

> ❌ **Prohibido (en la práctica).** Guardar `0` o `false` en las columnas del otro tipo. La tabla tendría datos que no existen (un curso libre con «evaluación al día = no») y ya no coincidiría con lo que muestra la ventana.

## <a id="m7-6"></a>7.6 `SQLException`

Todo método de JDBC declara `throws SQLException`. Lo que te importa de ella:

| Método | Qué entrega |
|---|---|
| `e.getMessage()` | El texto del error de MySQL, por ejemplo «Unknown column 'codgo'». |

No necesitas más. Tu DAO la envuelve en `PersistenciaException` y deja la original como causa.

> 💡 **Idea clave.** Mientras programas, si algo falla y no entiendes por qué, **mira el mensaje de la causa**. Un truco temporal: escribir el mensaje del `catch` incluyendo `e.getMessage()`. Así ves el error real de MySQL en la ventana. Antes de entregar, déjalo como pide el enunciado: un mensaje que diga qué operación falló.

## <a id="m7-7"></a>7.7 Por qué no concatenar valores

Dos razones, y **cualquiera** basta para que esté prohibido.

### 1. Inyección SQL

```java
// ❌ NO
String sql = "DELETE FROM curso WHERE codigo = '" + codigo + "'";
```

Si alguien escribe como código `x' OR '1'='1`, el SQL queda:

```sql
DELETE FROM curso WHERE codigo = 'x' OR '1'='1'
```

y **borra todo**. Con `?`, el valor viaja aparte y nunca se interpreta como SQL.

### 2. Errores de formato

Con concatenación tienes que poner comillas a los textos, cuidar los apóstrofes (`O'Higgins` rompe el SQL), los decimales con punto o coma, etc. Con `setString` y `setDouble`, el conector lo resuelve.

> 🧠 **Para memorizar.** **Valor que viene de un objeto o del usuario → `?` + `setXxx`.** Sin excepciones.

# <a id="m8"></a>Módulo 8 · El patrón DAO

## Qué es

**DAO** = *Data Access Object*, «objeto de acceso a datos». Es una clase cuyo **único trabajo** es guardar y recuperar objetos de un almacenamiento (aquí, MySQL).

El patrón tiene **dos piezas**:

| Pieza | En Capacitación | Quién la escribe |
|---|---|---|
| La **interfaz** con las operaciones | `CursoDAO` | El profe (🔒) |
| La **implementación** para un motor | `CursoDAOMySQL` | **Tú** |

## El contrato: `CursoDAO`

```java
public interface CursoDAO {
    List<Curso> obtenerTodos() throws PersistenciaException;
    void insertar(Curso curso) throws PersistenciaException;
    void actualizar(Curso curso) throws PersistenciaException;
    void eliminar(int id) throws PersistenciaException;
}
```

Lee también los **comentarios** de la interfaz en el proyecto. Dicen exactamente qué espera cada operación:

| Operación | Qué promete | SQL |
|---|---|---|
| `obtenerTodos()` | Todos los cursos, **cada uno como objeto de su subclase**, con todos sus datos y su `id`. | `SELECT` |
| `insertar(curso)` | Guarda un curso nuevo con sus datos y los de su tipo. El `id` lo genera la base. | `INSERT` |
| `actualizar(curso)` | Cambia **todos** los datos del curso con ese `id`. | `UPDATE ... WHERE id = ?` |
| `eliminar(id)` | Borra el curso con ese `id`. | `DELETE ... WHERE id = ?` |

> 💡 **Idea clave.** Una operación del DAO = un SQL. Las cuatro se escriben con **el mismo molde** (try-with-resources + catch que envuelve).

## El molde de toda operación

```java
@Override
public TIPO operacion(PARAMS) throws PersistenciaException {
    try (Connection conexion = ConexionBD.getConnection();
         PreparedStatement ps = conexion.prepareStatement(SQL_X)) {
        // 1. llenar los ?
        // 2. ejecutar
    } catch (SQLException e) {
        throw new PersistenciaException("No se pudo <operación> ...", e);
    }
}
```

> 🧠 **Para memorizar.** **Conexión y preparar en el `try (...)`. Llenar y ejecutar adentro. Envolver en el `catch`.**

## Dos métodos de apoyo (privados)

Las cuatro operaciones comparten trabajo. El profe lo separa en dos métodos privados:

| Método | Hace | Lo usan |
|---|---|---|
| `crearCurso(ResultSet rs)` | Convierte **una fila** en un objeto `Curso` de la subclase correcta. | `obtenerTodos` |
| `asignarParametros(ps, curso)` | Llena los `?` 1 a 8 con los datos de un objeto. | `insertar` y `actualizar` |

> 💡 **Idea clave.** `insertar` y `actualizar` envían **las mismas 8 columnas en el mismo orden**. Por eso comparten `asignarParametros`. `actualizar` solo agrega el `id` en el `?` número 9.

## Reglas del DAO para la prueba

1. La clase **implementa** la interfaz: `public class CursoDAOMySQL implements CursoDAO`.
2. Va en el paquete `dao`.
3. **No tiene atributos** con datos (ni listas ni conexiones guardadas). Solo constantes.
4. Pide la conexión **dentro** de cada método y la cierra al final (con `try (...)`).
5. **No** imprime nada ni muestra ventanas.
6. Cada `?` se llena con `setXxx`. Nada de concatenar valores.
7. Toda `SQLException` sale convertida en `PersistenciaException`.

> ❓ **Pregúntate.** ¿Por qué no guardar la `Connection` en un atributo del DAO y reutilizarla?
>
> Porque quedaría abierta todo el tiempo, y si MySQL se reinicia la conexión queda inválida. Además el enunciado pide cerrar los recursos al terminar cada operación.
# <a id="m9"></a>Módulo 9 · Capacitación fase por fase

Este es el corazón de la guía. Se arma la solución completa, **en el mismo orden en que conviene hacerlo en la prueba**, explicando cada línea.

| Fase | Qué se hace | Al terminar |
|---|---|---|
| 0 | Crear la base y ejecutar la aplicación tal cual. | La ventana avisa que falta el DAO. |
| 1 | `pom.xml` → `ConexionBD` → esqueleto del DAO → `MainController`. | «Conexión OK» y la ventana dice «Operación no implementada». |
| 2 | `obtenerTodos` e `insertar`. | Se registran cursos y aparecen al reabrir. |
| 3 | `actualizar` y `eliminar`. | Todo el enunciado cumplido. |

> 💡 **Idea clave.** Cada fase termina en un estado que **compila y se puede ejecutar**. Si se acaba el tiempo, entregas la última fase que funciona.

## <a id="m9-0"></a>Fase 0 · Punto de partida

1. Ejecuta `scripts/capacitacion_mysql.sql` completo.
2. Anota tabla, columnas, tipos e `id_tipo` (Módulo 5).
3. Ejecuta `Launcher` sin cambiar nada.

> ✅ **Verificación.** La ventana abre con la tabla vacía y el mensaje rojo: «Aún no hay una implementación de CursoDAO asignada en MainController». Eso es lo esperado: `dao` todavía es `null`.

<div class="pb"></div>

## <a id="m9-1"></a>Fase 1 · Configuración, conexión e integración

### Paso 1.1 · Conector en el `pom.xml`

Bajo el comentario `EA3` del `pom.xml`:

```xml
<dependency>
    <groupId>com.mysql</groupId>
    <artifactId>mysql-connector-j</artifactId>
    <version>9.1.0</version>
</dependency>
```

Recarga Maven.

> ✅ **Verificación.** `mysql-connector-j` aparece entre las dependencias y el proyecto compila.

### Paso 1.2 · Datos de conexión y prueba

En `ConexionBD`, completa las tres constantes:

```java
private static final String URL = "jdbc:mysql://localhost:3306/capacitacion";
private static final String USUARIO = "root";
private static final String CLAVE = "root";
```

Y al final de la clase agrega el `main` de prueba:

```java
public static void main(String[] args) {
    try (Connection conexion = getConnection()) {
        System.out.println("Conexión OK: " + conexion.getMetaData().getURL());
    } catch (SQLException e) {
        System.out.println("Error de conexión: " + e.getMessage());
    }
}
```

Ejecuta `ConexionBD` como programa.

> ✅ **Verificación.** La consola dice `Conexión OK: jdbc:mysql://localhost:3306/capacitacion`.

> ⚠️ **Atención.** Usuario y clave son los del MySQL del laboratorio. Si no es `root` / `root`, aparece `Access denied for user`. Pregunta los datos al comienzo de la prueba.

### Paso 1.3 · Esqueleto del DAO

Crea `dao/CursoDAOMySQL.java`. La idea es que **compile ya**, aunque no haga nada todavía:

```java
package cl.duoc.capacitacion.dao;

import cl.duoc.capacitacion.model.Curso;
import java.util.List;

public class CursoDAOMySQL implements CursoDAO {

    @Override
    public List<Curso> obtenerTodos() throws PersistenciaException {
        throw new PersistenciaException("Operación no implementada");
    }

    @Override
    public void insertar(Curso curso) throws PersistenciaException {
        throw new PersistenciaException("Operación no implementada");
    }

    @Override
    public void actualizar(Curso curso) throws PersistenciaException {
        throw new PersistenciaException("Operación no implementada");
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {
        throw new PersistenciaException("Operación no implementada");
    }
}
```

> 💡 **Idea clave.** ¿Por qué lanzar una excepción en vez de dejar los métodos vacíos? Porque un método que devuelve `List` **tiene que** devolver algo o lanzar algo. Y lanzar `PersistenciaException` hace que la ventana diga claramente qué falta.

> 💡 En IntelliJ: escribe `implements CursoDAO`, pon el cursor en la línea roja y usa **Alt+Enter → Implement methods**. Genera las cuatro firmas solo.

### Paso 1.4 · Asignar el DAO en el controlador

En `MainController`, en la línea marcada `EA3`, cambia `null`:

```java
private final CursoDAO dao = new CursoDAOMySQL();
```

E importa la clase:

```java
import cl.duoc.capacitacion.dao.CursoDAOMySQL;
```

> 🔒 **No modificar** nada más del controlador.

### Verificación de la fase 1

> ✅ **Verificación.** Ejecuta `Launcher`. La ventana abre y el área de mensajes dice «Error al leer la información: Operación no implementada». Eso **demuestra** que la ventana ya usa tu clase: el mensaje viene de tu `obtenerTodos`.

<div class="pb"></div>

## <a id="m9-2"></a>Fase 2 · Lectura e inserción

### Paso 2.1 · Imports del DAO

Agrega los imports que vas a necesitar:

```java
import cl.duoc.capacitacion.conexion.ConexionBD;
import cl.duoc.capacitacion.model.Curso;
import cl.duoc.capacitacion.model.CursoCertificado;
import cl.duoc.capacitacion.model.CursoLibre;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
```

> ⚠️ **Atención.** Importa `java.sql.Connection`, **no** otra `Connection` que te ofrezca el IDE (por ejemplo, de `com.mysql`). Tu código usa solo `java.sql`.

### Paso 2.2 · Constantes de tipo y `SQL_SELECT`

Al comienzo de la clase:

```java
private static final int TIPO_CERTIFICADO = 1;
private static final int TIPO_LIBRE = 2;

private static final String SQL_SELECT =
        "SELECT id, id_tipo, codigo, duracion_horas, cupo_maximo, "
        + "entidad_certificadora, evaluacion_al_dia, diploma_emitido, "
        + "inscritos FROM curso ORDER BY id";
```

> 🔍 **Línea por línea.**
> - `TIPO_CERTIFICADO = 1` y `TIPO_LIBRE = 2`: los mismos números que el script puso en `tipo_curso`.
> - El `SELECT` nombra **todas** las columnas. Podrías usar `SELECT *`, pero nombrarlas deja claro qué lees.
> - `ORDER BY id`: la tabla de la ventana aparece en el orden en que se registraron los cursos.
> - Cada pedazo termina con **espacio** antes de las comillas.

<div class="pb"></div>

### Paso 2.3 · `obtenerTodos`

```java
@Override
public List<Curso> obtenerTodos() throws PersistenciaException {
    List<Curso> cursos = new ArrayList<>();
    try (Connection conexion = ConexionBD.getConnection();
         PreparedStatement ps = conexion.prepareStatement(SQL_SELECT);
         ResultSet rs = ps.executeQuery()) {
        while (rs.next()) {
            cursos.add(crearCurso(rs));
        }
    } catch (SQLException e) {
        throw new PersistenciaException(
                "No se pudieron obtener los cursos de la base de datos.", e);
    }
    return cursos;
}
```

> 🔍 **Línea por línea.**
> 1. `List<Curso> cursos = new ArrayList<>();` — la lista que se devolverá. Se crea **antes** del `try` para poder devolverla después.
> 2. `Connection conexion = ConexionBD.getConnection();` — abre la conexión.
> 3. `PreparedStatement ps = conexion.prepareStatement(SQL_SELECT);` — prepara el `SELECT`. No tiene `?`, así que no hay nada que llenar.
> 4. `ResultSet rs = ps.executeQuery()` — ejecuta. El `ResultSet` también va en el `try (...)` para que se cierre.
> 5. `while (rs.next())` — recorre fila por fila.
> 6. `cursos.add(crearCurso(rs));` — convierte la fila actual en objeto (paso siguiente) y la agrega.
> 7. `catch (SQLException e)` — cualquier falla (sin conexión, columna mal escrita…) se convierte en `PersistenciaException` con un mensaje que dice **qué** falló.
> 8. `return cursos;` — fuera del `try`. Si la tabla está vacía, devuelve una lista vacía.

> ⚠️ **Atención.** Los tres recursos van **en el mismo** `try (...)`, separados por `;`. Si pones `ResultSet rs = ps.executeQuery()` **adentro** del bloque y no en los paréntesis, el `ResultSet` no se cierra automáticamente.

<div class="pb"></div>

### Paso 2.4 · `crearCurso`: de fila a objeto

Este método decide **qué subclase crear** según `id_tipo`:

```java
private Curso crearCurso(ResultSet rs) throws SQLException {
    Curso curso;
    if (rs.getInt("id_tipo") == TIPO_CERTIFICADO) {
        CursoCertificado certificado = new CursoCertificado(
                rs.getString("codigo"),
                rs.getInt("duracion_horas"),
                rs.getInt("cupo_maximo"),
                rs.getString("entidad_certificadora"),
                rs.getBoolean("evaluacion_al_dia"));
        if (rs.getBoolean("diploma_emitido")) {
            certificado.emitirDiploma();
        }
        curso = certificado;
    } else {
        curso = new CursoLibre(
                rs.getString("codigo"),
                rs.getInt("duracion_horas"),
                rs.getInt("cupo_maximo"),
                rs.getInt("inscritos"));
    }
    curso.setId(rs.getInt("id"));
    return curso;
}
```

> 🔍 **Línea por línea.**
> - `throws SQLException`: este método es **privado** y no implementa la interfaz, así que **sí puede** dejar pasar `SQLException`. La atrapa `obtenerTodos`, que lo llama dentro de su `try`.
> - `Curso curso;`: variable del tipo **padre**, para guardar cualquiera de las dos subclases.
> - `if (rs.getInt("id_tipo") == TIPO_CERTIFICADO)`: la columna `id_tipo` decide.
> - Los argumentos del constructor van **en el orden del constructor**, no en el orden de la tabla. Revisa la firma: `CursoCertificado(codigo, duracionHoras, cupoMaximo, entidadCertificadora, evaluacionAlDia)`.
> - `if (rs.getBoolean("diploma_emitido")) certificado.emitirDiploma();`: el diploma **no** va en el constructor; se marca después.
> - `curso = certificado;`: se guarda en la variable padre (un `CursoCertificado` **es un** `Curso`).
> - En el `else` (libre) solo se leen las columnas del libre. Nunca se lee `entidad_certificadora` de un libre (sería `null` y el constructor lo rechazaría).
> - `curso.setId(rs.getInt("id"));`: **imprescindible**. Sin esto, editar y eliminar no funcionan.

> ⚠️ **Atención.** ¿Por qué `certificado` y `curso` son dos variables? Porque `emitirDiploma()` es de `CursoCertificado`. Con una variable de tipo `Curso` no podrías llamarlo.

> ❓ **Pregúntate.** Si llamaras al constructor de `CursoLibre` con `rs.getInt("inscritos")` para un certificado, ¿qué pasaría?
>
> `inscritos` es `NULL` en un certificado, así que `getInt` devolvería 0 y se crearía un `CursoLibre` falso con 0 inscritos. Por eso `id_tipo` decide primero.

<div class="pb"></div>

### Verificación intermedia

> ✅ **Verificación.** Con `obtenerTodos` listo (aunque `insertar` siga en esqueleto), la ventana abre con la tabla vacía **sin ningún mensaje de error**. Registrar todavía dice «Operación no implementada».

### Paso 2.5 · `SQL_INSERT` y el mapa de parámetros

```java
private static final String SQL_INSERT =
        "INSERT INTO curso (id_tipo, codigo, duracion_horas, cupo_maximo, "
        + "entidad_certificadora, evaluacion_al_dia, diploma_emitido, "
        + "inscritos) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
```

> 💡 **Idea clave.** El `id` **no** aparece: lo genera MySQL. Son **8** columnas y **8** `?`.

Antes de programar, arma el **mapa de parámetros** en papel. Es la herramienta más útil de toda la prueba:

| ? | Columna | Certificado | Libre |
|:---:|---|---|---|
| 1 | `id_tipo` | `TIPO_CERTIFICADO` | `TIPO_LIBRE` |
| 2 | `codigo` | `getCodigo()` | `getCodigo()` |
| 3 | `duracion_horas` | `getDuracionHoras()` | `getDuracionHoras()` |
| 4 | `cupo_maximo` | `getCupoMaximo()` | `getCupoMaximo()` |
| 5 | `entidad_certificadora` | `getEntidadCertificadora()` | `setNull(VARCHAR)` |
| 6 | `evaluacion_al_dia` | `isEvaluacionAlDia()` | `setNull(BOOLEAN)` |
| 7 | `diploma_emitido` | `tieneDiplomaEmitido()` | `setNull(BOOLEAN)` |
| 8 | `inscritos` | `setNull(INTEGER)` | `getInscritos()` |

> 🧠 **Para memorizar.** Cómo se arma el mapa:
> 1. Una fila por columna del `INSERT`, en el **mismo orden**.
> 2. Las filas comunes (2 a 4) usan el mismo getter en las dos columnas.
> 3. Las del tipo A tienen getter en A y `setNull` en B. Las del tipo B, al revés.
> 4. El `Types` del `setNull` sale del tipo de la columna en el script.

<div class="pb"></div>

### Paso 2.6 · `asignarParametros`

El mapa pasado a código:

```java
private void asignarParametros(PreparedStatement ps, Curso curso)
        throws SQLException {
    ps.setString(2, curso.getCodigo());
    ps.setInt(3, curso.getDuracionHoras());
    ps.setInt(4, curso.getCupoMaximo());
    if (curso instanceof CursoCertificado certificado) {
        ps.setInt(1, TIPO_CERTIFICADO);
        ps.setString(5, certificado.getEntidadCertificadora());
        ps.setBoolean(6, certificado.isEvaluacionAlDia());
        ps.setBoolean(7, certificado.tieneDiplomaEmitido());
        ps.setNull(8, Types.INTEGER);
    } else if (curso instanceof CursoLibre libre) {
        ps.setInt(1, TIPO_LIBRE);
        ps.setNull(5, Types.VARCHAR);
        ps.setNull(6, Types.BOOLEAN);
        ps.setNull(7, Types.BOOLEAN);
        ps.setInt(8, libre.getInscritos());
    }
}
```

> 🔍 **Línea por línea.**
> - Primero los **comunes** (2, 3, 4): se pueden leer desde `curso` porque esos getters están en la clase padre.
> - Después, según la subclase, el `?` 1 (el tipo) y los específicos (5 a 8).
> - El orden en que llamas a los `set` **no importa**: lo que importa es el **número** de cada `?`. Aquí el 1 va dentro del `if` porque depende del tipo.
> - Cada rama llena **los 8** `?` en total (3 comunes + 5 propios). Cuenta: si una rama llena menos, aparece `No value specified for parameter n`.

> ✅ **Verificación.** Para cada rama, revisa con el dedo que estén los números del 1 al 8, cada uno **una sola vez**.

### Paso 2.7 · `insertar`

```java
@Override
public void insertar(Curso curso) throws PersistenciaException {
    try (Connection conexion = ConexionBD.getConnection();
         PreparedStatement ps = conexion.prepareStatement(SQL_INSERT)) {
        asignarParametros(ps, curso);
        ps.executeUpdate();
    } catch (SQLException e) {
        throw new PersistenciaException(
                "No se pudo insertar el curso " + curso.getCodigo() + ".", e);
    }
}
```

> 🔍 **Línea por línea.**
> - Solo dos recursos: un `INSERT` no devuelve filas, así que no hay `ResultSet`.
> - `asignarParametros(ps, curso)` llena los 8 `?`.
> - `ps.executeUpdate()` ejecuta. El número de filas no se usa: si el `INSERT` falla, ya lanza `SQLException`.
> - El mensaje incluye el código del curso: «No se pudo insertar el curso CERT-01.» Así el usuario sabe **qué** falló.

> 💡 **Idea clave.** Concatenar `curso.getCodigo()` en el **mensaje de error** está bien: es texto para el usuario, no SQL.

<div class="pb"></div>

### Verificación de la fase 2

Registra los datos de prueba del enunciado:

| Tipo | Código | Duración | Cupo | Datos específicos | Costo |
|---|---|:---:|:---:|---|---|
| Certificado | CERT-01 | 40 | 25 | SENCE · Evaluación sí · Diploma sí | $85.000 |
| Certificado | CERT-02 | 60 | 30 | ChileValora · Evaluación no · Diploma no | $102.000 |
| Libre | LIB-01 | 12 | 40 | 35 inscritos | $49.500 |
| Libre | LIB-02 | 8 | 20 | 15 inscritos | $45.000 |

> ✅ **Verificación.**
> - Los cuatro cursos aparecen con esos costos.
> - Al **cerrar y reabrir** la aplicación siguen ahí: ahora vienen de MySQL.
> - CERT-01 muestra **Sí** en Diploma después de reabrir. Si muestra No, falta `emitirDiploma()` en `crearCurso`.
> - Editar y eliminar todavía dicen «Operación no implementada».

> 💡 **Cálculo de costos, por si te lo preguntan:** Certificado $85.000, +20% si la evaluación **no** está al día → CERT-02 = 85.000 × 1,2 = $102.000. Libre $45.000, +10% si hay más de 20 inscritos → LIB-01 = 45.000 × 1,1 = $49.500.

<div class="pb"></div>

## <a id="m9-3"></a>Fase 3 · Actualización y eliminación

### Paso 3.1 · `SQL_UPDATE`

```java
private static final String SQL_UPDATE =
        "UPDATE curso SET id_tipo = ?, codigo = ?, duracion_horas = ?, "
        + "cupo_maximo = ?, entidad_certificadora = ?, "
        + "evaluacion_al_dia = ?, diploma_emitido = ?, inscritos = ? "
        + "WHERE id = ?";
```

> 💡 **Idea clave.** Las columnas van **en el mismo orden que en el `INSERT`**. Así los `?` 1 a 8 son idénticos y reutilizas `asignarParametros`. El `id` queda **al final**, en el `?` **9**.

### Paso 3.2 · `actualizar`

```java
@Override
public void actualizar(Curso curso) throws PersistenciaException {
    int filas;
    try (Connection conexion = ConexionBD.getConnection();
         PreparedStatement ps = conexion.prepareStatement(SQL_UPDATE)) {
        asignarParametros(ps, curso);
        ps.setInt(9, curso.getId());
        filas = ps.executeUpdate();
    } catch (SQLException e) {
        throw new PersistenciaException(
                "No se pudo actualizar el curso " + curso.getCodigo() + ".", e);
    }
    if (filas == 0) {
        throw new PersistenciaException(
                "No se pudo actualizar: no existe el curso con id "
                + curso.getId() + ".");
    }
}
```

> 🔍 **Línea por línea.**
> - `int filas;` afuera del `try`, porque se usa después (Módulo 4.3).
> - `asignarParametros(ps, curso)` llena 1 a 8, igual que en `insertar`.
> - `ps.setInt(9, curso.getId())` llena el `WHERE id = ?`. El `id` lo puso el controlador con `setId` antes de llamar.
> - `filas = ps.executeUpdate()` guarda cuántas filas cambiaron.
> - `if (filas == 0)` → no existía ese `id`: se informa con `PersistenciaException` **sin causa** (no hubo `SQLException`).

> ⚠️ **Atención.** Se actualizan **todas** las columnas, incluso las que no cambiaron. Es lo que pide la interfaz («modifica todos los datos») y es más simple que actualizar solo una.

> ✅ **Verificación.** Edita CERT-02 y marca Evaluación al día: su costo pasa a **$85.000** y su diploma sigue en **No**.

<div class="pb"></div>

### Paso 3.3 · `SQL_DELETE` y `eliminar`

```java
private static final String SQL_DELETE = "DELETE FROM curso WHERE id = ?";
```

```java
@Override
public void eliminar(int id) throws PersistenciaException {
    int filas;
    try (Connection conexion = ConexionBD.getConnection();
         PreparedStatement ps = conexion.prepareStatement(SQL_DELETE)) {
        ps.setInt(1, id);
        filas = ps.executeUpdate();
    } catch (SQLException e) {
        throw new PersistenciaException(
                "No se pudo eliminar el curso con id " + id + ".", e);
    }
    if (filas == 0) {
        throw new PersistenciaException(
                "No se pudo eliminar: no existe el curso con id " + id + ".");
    }
}
```

> 🔍 **Línea por línea.**
> - Recibe un `int id`, no un `Curso`: para borrar basta el identificador.
> - Un solo `?`, el 1.
> - Misma lógica de `filas == 0` que en `actualizar`.

### Verificación final (la del enunciado)

> ✅ **Lista de verificación.**
> - [ ] Los cuatro cursos de prueba quedan registrados con sus costos.
> - [ ] CERT-02 con la evaluación al día: $85.000, diploma No.
> - [ ] Al cerrar y reabrir aparecen los mismos cursos, con CERT-02 cambiado y CERT-01 con diploma Sí.
> - [ ] Se elimina LIB-02 y al reabrir ya no aparece.
> - [ ] Con MySQL **apagado**, la ventana abre, muestra un mensaje de error y no se cae. La consola no muestra errores.
> - [ ] `SELECT * FROM curso;` muestra lo mismo que la ventana, incluido `diploma_emitido`.

> 💡 Para probar «sin MySQL»: detén el servicio de MySQL (o cambia por un momento el puerto de la URL a uno equivocado, **y recuerda devolverlo**).

<div class="pb"></div>

## <a id="m9-4"></a>El DAO completo

Así queda la clase entera, con comentarios mínimos. Léela de corrido para ver la estructura total.

```java
package cl.duoc.capacitacion.dao;

import cl.duoc.capacitacion.conexion.ConexionBD;
import cl.duoc.capacitacion.model.Curso;
import cl.duoc.capacitacion.model.CursoCertificado;
import cl.duoc.capacitacion.model.CursoLibre;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class CursoDAOMySQL implements CursoDAO {

    // Tipos de la tabla tipo_curso
    private static final int TIPO_CERTIFICADO = 1;
    private static final int TIPO_LIBRE = 2;

    // Sentencias SQL
    private static final String SQL_SELECT =
            "SELECT id, id_tipo, codigo, duracion_horas, cupo_maximo, "
            + "entidad_certificadora, evaluacion_al_dia, diploma_emitido, "
            + "inscritos FROM curso ORDER BY id";

    private static final String SQL_INSERT =
            "INSERT INTO curso (id_tipo, codigo, duracion_horas, "
            + "cupo_maximo, entidad_certificadora, evaluacion_al_dia, "
            + "diploma_emitido, inscritos) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String SQL_UPDATE =
            "UPDATE curso SET id_tipo = ?, codigo = ?, duracion_horas = ?, "
            + "cupo_maximo = ?, entidad_certificadora = ?, "
            + "evaluacion_al_dia = ?, diploma_emitido = ?, inscritos = ? "
            + "WHERE id = ?";

    private static final String SQL_DELETE =
            "DELETE FROM curso WHERE id = ?";
```

<div class="pb"></div>

```java
    // Obtener todos
    @Override
    public List<Curso> obtenerTodos() throws PersistenciaException {
        List<Curso> cursos = new ArrayList<>();
        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(SQL_SELECT);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                cursos.add(crearCurso(rs));
            }
        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No se pudieron obtener los cursos de la base de datos.",
                    e);
        }
        return cursos;
    }

    // Insertar
    @Override
    public void insertar(Curso curso) throws PersistenciaException {
        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(SQL_INSERT)) {
            asignarParametros(ps, curso);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No se pudo insertar el curso " + curso.getCodigo() + ".",
                    e);
        }
    }
```

<div class="pb"></div>

```java
    // Actualizar
    @Override
    public void actualizar(Curso curso) throws PersistenciaException {
        int filas;
        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(SQL_UPDATE)) {
            asignarParametros(ps, curso);
            ps.setInt(9, curso.getId());
            filas = ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No se pudo actualizar el curso " + curso.getCodigo()
                    + ".", e);
        }
        if (filas == 0) {
            throw new PersistenciaException(
                    "No se pudo actualizar: no existe el curso con id "
                    + curso.getId() + ".");
        }
    }
```

<div class="pb"></div>

```java
    // Eliminar
    @Override
    public void eliminar(int id) throws PersistenciaException {
        int filas;
        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(SQL_DELETE)) {
            ps.setInt(1, id);
            filas = ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No se pudo eliminar el curso con id " + id + ".", e);
        }
        if (filas == 0) {
            throw new PersistenciaException(
                    "No se pudo eliminar: no existe el curso con id "
                    + id + ".");
        }
    }

    // Apoyo: fila -> objeto
    private Curso crearCurso(ResultSet rs) throws SQLException {
        Curso curso;
        if (rs.getInt("id_tipo") == TIPO_CERTIFICADO) {
            CursoCertificado certificado = new CursoCertificado(
                    rs.getString("codigo"),
                    rs.getInt("duracion_horas"),
                    rs.getInt("cupo_maximo"),
                    rs.getString("entidad_certificadora"),
                    rs.getBoolean("evaluacion_al_dia"));
            if (rs.getBoolean("diploma_emitido")) {
                certificado.emitirDiploma();
            }
            curso = certificado;
        } else {
            curso = new CursoLibre(
                    rs.getString("codigo"),
                    rs.getInt("duracion_horas"),
                    rs.getInt("cupo_maximo"),
                    rs.getInt("inscritos"));
        }
        curso.setId(rs.getInt("id"));
        return curso;
    }
```

<div class="pb"></div>

```java
    // Apoyo: objeto -> parámetros 1 a 8 (insertar y actualizar)
    private void asignarParametros(PreparedStatement ps, Curso curso)
            throws SQLException {
        ps.setString(2, curso.getCodigo());
        ps.setInt(3, curso.getDuracionHoras());
        ps.setInt(4, curso.getCupoMaximo());
        if (curso instanceof CursoCertificado certificado) {
            ps.setInt(1, TIPO_CERTIFICADO);
            ps.setString(5, certificado.getEntidadCertificadora());
            ps.setBoolean(6, certificado.isEvaluacionAlDia());
            ps.setBoolean(7, certificado.tieneDiplomaEmitido());
            ps.setNull(8, Types.INTEGER);
        } else if (curso instanceof CursoLibre libre) {
            ps.setInt(1, TIPO_LIBRE);
            ps.setNull(5, Types.VARCHAR);
            ps.setNull(6, Types.BOOLEAN);
            ps.setNull(7, Types.BOOLEAN);
            ps.setInt(8, libre.getInscritos());
        }
    }
}
```

> 🧠 **Para memorizar.** La forma de la clase: **2 constantes de tipo · 4 constantes SQL · 4 operaciones públicas · 2 métodos de apoyo privados.**

# <a id="m10"></a>Módulo 10 · Cómo usa el controlador tu DAO

No modificas el controlador, pero entender **cuándo** llama a tu DAO te ayuda a encontrar errores. Estos son los cuatro lugares.

## 1. Al abrir la ventana: `cargarTabla()`

```java
private void cargarTabla() {
    if (!hayDao()) {
        tabla.getItems().clear();
        return;
    }
    try {
        tabla.setItems(FXCollections.observableArrayList(dao.obtenerTodos()));
    } catch (PersistenciaException e) {
        tabla.getItems().clear();
        mostrarError("Error al leer la información: " + e.getMessage());
    }
}
```

- Se llama al iniciar (`initialize`) y **después de cada operación** que funciona.
- Si tu `obtenerTodos` lanza `PersistenciaException`, aparece «Error al leer la información: » **más tu mensaje**.

> 💡 **Idea clave.** Por eso, sin MySQL, la ventana muestra «Error al leer la información: No se pudieron obtener los cursos de la base de datos.» La primera mitad la pone el controlador y la segunda, **tu DAO**.

## 2. Registrar o guardar cambios: `onRegistrar()`

```java
if (enEdicion == null) {
    dao.insertar(curso);
    ...
} else {
    curso.setId(enEdicion.getId());
    dao.actualizar(curso);
    ...
}
```

- `enEdicion` es el curso que se seleccionó al presionar **Editar**. Si es `null`, se está registrando uno nuevo.
- Al editar, el controlador crea un objeto **nuevo** con los datos del formulario y le copia el `id` del seleccionado. Ese `id` llega a tu `actualizar` y va en el `?` 9.

> ⚠️ **Atención.** Si en `crearCurso` no pusiste `setId`, el seleccionado tiene `id` 0, el nuevo objeto también, y tu `UPDATE ... WHERE id = 0` cambia **0 filas**. Gracias al `if (filas == 0)`, verás «No se pudo actualizar: no existe el curso con id 0.» Ese mensaje es la pista.

## 3. Eliminar: `onEliminar()`

```java
dao.eliminar(seleccionado.getId());
```

Le pasa a tu DAO **solo el `id`** del curso seleccionado en la tabla.

## 4. Cuando `dao` es `null`: `hayDao()`

Antes de la fase 1, `dao` es `null` y `hayDao()` muestra «Aún no hay una implementación de CursoDAO asignada». No llama a ningún método, así que no hay `NullPointerException`.

## Resumen de mensajes

| Mensaje en la ventana | Lo genera | Significa |
|---|---|---|
| «Aún no hay una implementación de CursoDAO asignada…» | Controlador | `dao` sigue en `null` (falta la fase 1.4). |
| «Error al leer la información: Operación no implementada» | Tu esqueleto | Fase 1 lista, falta `obtenerTodos`. |
| «Error al leer la información: No se pudieron obtener…» | Tu `obtenerTodos` | Falló el `SELECT` (sin conexión, columna mal escrita…). |
| «No se pudo insertar el curso …» | Tu `insertar` | Falló el `INSERT`. |
| «No se pudo actualizar: no existe el curso con id …» | Tu `actualizar` | `filas == 0`. Muchas veces: falta `setId`. |
| «Curso … registrado correctamente.» | Controlador | Todo bien. |

# <a id="m11"></a>Módulo 11 · Errores típicos y cómo leerlos

## Cómo encontrar el error real

Tu DAO muestra un mensaje general («No se pudo insertar el curso CERT-01.»). El error **real** de MySQL está en la causa. Mientras programas, para verlo:

1. **Opción rápida:** cambia por un momento el mensaje del `catch` a `"No se pudo insertar ...: " + e.getMessage()`. Así lo ves en la ventana.
2. **Opción depurador:** pon un *breakpoint* en la línea del `throw` y mira el valor de `e`.

> ⚠️ **Atención.** Antes de entregar, **vuelve** al mensaje normal. El enunciado pide que el mensaje indique qué operación falló, no el texto técnico de MySQL.

## Errores de compilación

| Mensaje (resumido) | Causa | Solución |
|---|---|---|
| `unreported exception SQLException; must be caught or declared to be thrown` | Usaste JDBC fuera de un `try` que atrape `SQLException`. | Mete esa línea en el `try (...)` con su `catch`. |
| `overridden method does not throw SQLException` | Pusiste `throws SQLException` en un método de la interfaz. | Quita ese `throws` y atrapa la `SQLException` adentro. |
| `CursoDAOMySQL is not abstract and does not override abstract method …` | Falta implementar alguno de los 4 métodos, o la firma no coincide. | Revisa nombre, parámetros y tipo de retorno. |
| `cannot find symbol: method getInscritos()` | Llamaste un método de la subclase sobre una variable `Curso`. | Usa `instanceof` con variable (Módulo 4.4). |
| `variable filas might not have been initialized` | Usas `filas` sin que el compilador vea que siempre se asigna. | Revisa que el `catch` **lance** la excepción (con `throw`). |
| `cannot find symbol: class Types` | Falta `import java.sql.Types;`. | Agrégalo. |

## Errores al ejecutar (los dice MySQL)

| Mensaje de MySQL | Causa | Solución |
|---|---|---|
| `Communications link failure` | MySQL apagado o puerto equivocado. | Enciende MySQL; revisa el `3306` de la URL. |
| `Access denied for user 'root'@'localhost'` | Usuario o clave incorrectos. | Corrige `USUARIO` y `CLAVE` en `ConexionBD`. |
| `Unknown database 'capacitacion'` | No ejecutaste el script, o la URL tiene otro nombre. | Ejecuta el script; revisa el nombre en la URL. |
| `No suitable driver found for jdbc:mysql://…` | Falta el conector, o la URL está mal (`jdbc:mysql:` mal escrito). | Agrega la dependencia y recarga Maven. |
| `Unknown column 'codgo' in 'field list'` | Nombre de columna mal escrito. | Compara letra por letra con el script. |
| `You have an error in your SQL syntax … near '…'` | Falta un espacio entre dos pedazos del SQL, o falta una coma. | Revisa los finales de cada `"..."`. |
| `Unknown column 'id'` (o una columna que **sí** existe) | También puede ser un espacio que falta: `inscritosFROM` se lee como una sola palabra. | Revisa los finales de cada `"..."`. |
| `No value specified for parameter 8` | Un `?` sin llenar. | Revisa `asignarParametros`: cada rama del 1 al 8. |
| `Parameter index out of range (9 > number of parameters, which is 8)` | Usaste un número de `?` que no existe. | Cuenta los `?` del SQL. |
| `Check constraint 'ck_curso_…' is violated` | Un valor fuera de rango, casi siempre por `?` **cruzados**. | Revisa el mapa de parámetros. |
| `Cannot add or update a child row: a foreign key constraint fails` | `id_tipo` con un valor que no es 1 ni 2. | Revisa `TIPO_CERTIFICADO` y `TIPO_LIBRE`. |
| `Column 'codigo' cannot be null` | Pasaste `null` en una columna `NOT NULL`. | Revisa que llenes el `?` correcto con el getter correcto. |

## Errores silenciosos (no aparece ningún mensaje)

Son los peores, porque la aplicación «funciona», pero mal.

| Síntoma | Causa | Dónde mirar |
|---|---|---|
| Después de reabrir, el diploma de CERT-01 sale «No» | Falta `emitirDiploma()` al leer. | `crearCurso` |
| Editar dice «no existe el curso con id 0» | Falta `setId` al leer. | `crearCurso` |
| Eliminar no borra nada y no avisa | Falta el `if (filas == 0)`, y además el `id` es 0. | `eliminar` y `crearCurso` |
| Un libre aparece en MySQL con `evaluacion_al_dia = 0` | Usaste `setBoolean(6, false)` en vez de `setNull`. | `asignarParametros` |
| La duración aparece en la columna Cupo | `?` 3 y 4 cruzados (y los valores pasaron la `CHECK`). | `asignarParametros` |
| Todos los cursos salen como libres | Comparaste `id_tipo` con el número equivocado. | `crearCurso` |

> 💡 **Idea clave.** Casi todos los errores silenciosos están en los **dos métodos de apoyo**. Si algo raro pasa, revisa primero `crearCurso` y `asignarParametros`.
