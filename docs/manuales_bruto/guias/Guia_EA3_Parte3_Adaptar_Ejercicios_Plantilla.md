# <a id="m12"></a>Módulo 12 · Adaptar la solución a cualquier caso

En la prueba el caso puede ser otro: plantas, funciones de cine, excursiones, carreteras… **La estructura del DAO es siempre la misma.** Solo cambian los nombres y las columnas.

> 💡 **Idea clave.** No memorices Capacitación palabra por palabra. Memoriza **la forma** y aprende a **leer** el caso nuevo.

## La receta en 8 pasos

1. **Lee el script.** Anota tabla, columnas en orden, tipo de cada columna, `id_tipo` (1 = ?, 2 = ?) y cuáles son de cada subclase.
2. **Lee el modelo.** Anota los **constructores** de las dos subclases (orden de los parámetros) y los **getters** (ojo con los `boolean`: `isXxx()` o `tieneXxx()` o `estaXxx()`).
3. **Busca el dato que se «marca».** Un método de la interfaz que no va en el constructor (`emitirDiploma`, `marcarListaParaDespacho`, `marcarReembolsada`…). Anota **en qué subclase** está.
4. **Escribe los 4 SQL** como constantes. Mismo orden de columnas en `INSERT` y `UPDATE`. Sin `id` en el `INSERT`. `id` al final del `UPDATE`.
5. **Arma el mapa de parámetros** en papel (Módulo 9, paso 2.5).
6. **Escribe `crearXxx(rs)`**: `id_tipo` decide, constructor en el orden del modelo, marcar el dato si viene `true`, `setId` al final.
7. **Escribe `asignarParametros(ps, x)`**: comunes primero, después cada rama con su tipo, sus getters y `setNull` para lo del otro tipo.
8. **Escribe las 4 operaciones** con el molde. Cambia solo el nombre de la variable, el SQL y el texto del mensaje.

## Tabla de traducción

| En Capacitación | Lo buscas en el caso nuevo |
|---|---|
| `curso` (tabla) | `CREATE TABLE ...` del script |
| `Curso` (padre) | La clase abstracta del modelo |
| `CursoCertificado` / `CursoLibre` | Las dos subclases |
| `TIPO_CERTIFICADO = 1` / `TIPO_LIBRE = 2` | Los `INSERT INTO tipo_...` del script |
| `ConDiploma` / `emitirDiploma()` | La interfaz del modelo y su método para marcar |
| `CursoDAO` | La interfaz del paquete `dao` |
| `crearCurso` | `crearPlanta`, `crearFuncion`… |
| `"No se pudo insertar el curso "` | «la planta», «la función»… |

<div class="pb"></div>

## Ejemplo 1 · Vivero

### Lo que se lee del caso

```sql
CREATE TABLE planta (
    id                     INT           NOT NULL AUTO_INCREMENT,
    id_tipo                INT           NOT NULL,
    nombre                 VARCHAR(100)  NOT NULL,
    altura_cm              INT           NOT NULL,
    cantidad               INT           NOT NULL,
    volumen_maceta_litros  DECIMAL(6,2)  NULL,
    especie                VARCHAR(100)  NULL,
    resistente_heladas     BOOLEAN       NULL,
    lista_para_despacho    BOOLEAN       NULL, ...
-- tipo_planta: 1 = 'Interior', 2 = 'Exterior'
```

```java
public PlantaInterior(String nombre, int alturaCm, int cantidad,
                      double volumenMacetaLitros)
public PlantaExterior(String nombre, int alturaCm, int cantidad,
                      String especie, boolean resistenteHeladas)
// Despachable (la implementa PlantaExterior):
//   estaListaParaDespacho()  /  marcarListaParaDespacho()
```

> ⚠️ **Atención.** Aquí el dato que se marca está en el **tipo 2** (Exterior), no en el 1 como en Capacitación. Y hay un `DECIMAL`: se usa `setDouble` / `getDouble` y `Types.DECIMAL`.

### Mapa de parámetros

| ? | Columna | Interior | Exterior |
|:---:|---|---|---|
| 1 | `id_tipo` | `TIPO_INTERIOR` (1) | `TIPO_EXTERIOR` (2) |
| 2 | `nombre` | `getNombre()` | `getNombre()` |
| 3 | `altura_cm` | `getAlturaCm()` | `getAlturaCm()` |
| 4 | `cantidad` | `getCantidad()` | `getCantidad()` |
| 5 | `volumen_maceta_litros` | `setDouble(getVolumenMacetaLitros())` | `setNull(DECIMAL)` |
| 6 | `especie` | `setNull(VARCHAR)` | `getEspecie()` |
| 7 | `resistente_heladas` | `setNull(BOOLEAN)` | `isResistenteHeladas()` |
| 8 | `lista_para_despacho` | `setNull(BOOLEAN)` | `estaListaParaDespacho()` |

<div class="pb"></div>

### `crearPlanta`

```java
private Planta crearPlanta(ResultSet rs) throws SQLException {
    Planta planta;
    if (rs.getInt("id_tipo") == TIPO_INTERIOR) {
        planta = new PlantaInterior(
                rs.getString("nombre"),
                rs.getInt("altura_cm"),
                rs.getInt("cantidad"),
                rs.getDouble("volumen_maceta_litros"));
    } else {
        PlantaExterior exterior = new PlantaExterior(
                rs.getString("nombre"),
                rs.getInt("altura_cm"),
                rs.getInt("cantidad"),
                rs.getString("especie"),
                rs.getBoolean("resistente_heladas"));
        if (rs.getBoolean("lista_para_despacho")) {
            exterior.marcarListaParaDespacho();
        }
        planta = exterior;
    }
    planta.setId(rs.getInt("id"));
    return planta;
}
```

> 💡 Ahora la variable auxiliar (`exterior`) está en el `else`, porque el dato que se marca es del tipo 2. La rama del tipo 1 asigna directo a `planta`.

### `asignarParametros`

```java
private void asignarParametros(PreparedStatement ps, Planta planta)
        throws SQLException {
    ps.setString(2, planta.getNombre());
    ps.setInt(3, planta.getAlturaCm());
    ps.setInt(4, planta.getCantidad());
    if (planta instanceof PlantaInterior interior) {
        ps.setInt(1, TIPO_INTERIOR);
        ps.setDouble(5, interior.getVolumenMacetaLitros());
        ps.setNull(6, Types.VARCHAR);
        ps.setNull(7, Types.BOOLEAN);
        ps.setNull(8, Types.BOOLEAN);
    } else if (planta instanceof PlantaExterior exterior) {
        ps.setInt(1, TIPO_EXTERIOR);
        ps.setNull(5, Types.DECIMAL);
        ps.setString(6, exterior.getEspecie());
        ps.setBoolean(7, exterior.isResistenteHeladas());
        ps.setBoolean(8, exterior.estaListaParaDespacho());
    }
}
```

<div class="pb"></div>

## Ejemplo 2 · Películas (9 columnas)

### Lo que se lee del caso

```sql
CREATE TABLE funcion (
    id                 INT           NOT NULL AUTO_INCREMENT,
    id_tipo            INT           NOT NULL,
    pelicula           VARCHAR(100)  NOT NULL,
    duracion_min       INT           NOT NULL,
    entradas           INT           NOT NULL,
    sala               VARCHAR(100)  NULL,
    es_3d              BOOLEAN       NULL,
    distribuidora      VARCHAR(100)  NULL,
    dias_en_cartelera  INT           NULL,
    reembolsada        BOOLEAN       NULL, ...
-- tipo_funcion: 1 = 'Función regular', 2 = 'Función popular'
```

```java
public FuncionRegular(String pelicula, int duracionMin, int entradas,
                      String sala, boolean es3D)
public FuncionPopular(String pelicula, int duracionMin, int entradas,
                      String distribuidora, int diasEnCartelera)
// Reembolsable (la implementa FuncionPopular):
//   estaReembolsada()  /  marcarReembolsada()
```

> ⚠️ **Atención.** Aquí hay **9** columnas sin contar el `id`. Entonces el `INSERT` tiene **9** `?` y en el `UPDATE` el `id` va en el `?` **10**.

### Mapa de parámetros

| ? | Columna | Regular | Popular |
|:---:|---|---|---|
| 1 | `id_tipo` | `TIPO_REGULAR` (1) | `TIPO_POPULAR` (2) |
| 2 | `pelicula` | `getPelicula()` | `getPelicula()` |
| 3 | `duracion_min` | `getDuracionMin()` | `getDuracionMin()` |
| 4 | `entradas` | `getEntradas()` | `getEntradas()` |
| 5 | `sala` | `getSala()` | `setNull(VARCHAR)` |
| 6 | `es_3d` | `isEs3D()` | `setNull(BOOLEAN)` |
| 7 | `distribuidora` | `setNull(VARCHAR)` | `getDistribuidora()` |
| 8 | `dias_en_cartelera` | `setNull(INTEGER)` | `getDiasEnCartelera()` |
| 9 | `reembolsada` | `setNull(BOOLEAN)` | `estaReembolsada()` |

### Los SQL de Películas

```java
private static final String SQL_INSERT =
        "INSERT INTO funcion (id_tipo, pelicula, duracion_min, entradas, "
        + "sala, es_3d, distribuidora, dias_en_cartelera, reembolsada) "
        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

private static final String SQL_UPDATE =
        "UPDATE funcion SET id_tipo = ?, pelicula = ?, duracion_min = ?, "
        + "entradas = ?, sala = ?, es_3d = ?, distribuidora = ?, "
        + "dias_en_cartelera = ?, reembolsada = ? WHERE id = ?";
```

Y en `actualizar`: `ps.setInt(10, funcion.getId());`

> 🧠 **Para memorizar.** **N columnas sin el id → N `?` en el `INSERT` → el `id` del `UPDATE` va en el `?` N + 1.**

# <a id="m13"></a>Módulo 13 · Ejercicios en papel

Resuélvelos en una hoja o mentalmente. Las soluciones están en el Módulo 14. **Intenta antes de mirar.**

## Ejercicio 1 · Orden

Ordena los pasos de la fase 1:

- (a) Asignar el DAO en `MainController`.
- (b) Completar URL, usuario y clave.
- (c) Agregar `mysql-connector-j` y recargar Maven.
- (d) Crear el esqueleto de `CursoDAOMySQL`.
- (e) Ejecutar el `main` de `ConexionBD`.

## Ejercicio 2 · ¿`executeQuery` o `executeUpdate`?

1. `SELECT * FROM curso ORDER BY id`
2. `DELETE FROM curso WHERE id = ?`
3. `INSERT INTO curso (...) VALUES (...)`
4. `UPDATE curso SET ... WHERE id = ?`

¿Qué devuelve cada uno?

## Ejercicio 3 · Completa los espacios

```java
@Override
public List<Curso> obtenerTodos() throws ________________ {
    List<Curso> cursos = new ArrayList<>();
    try (Connection conexion = ConexionBD.________________();
         PreparedStatement ps = conexion.________________(SQL_SELECT);
         ResultSet rs = ps.________________()) {
        while (rs.________()) {
            cursos.add(crearCurso(rs));
        }
    } catch (________________ e) {
        throw new PersistenciaException(
                "No se pudieron obtener los cursos de la base de datos.", ___);
    }
    return cursos;
}
```

<div class="pb"></div>

## Ejercicio 4 · Encuentra los 6 errores

```java
public void insertar(Curso curso) throws SQLException {
    Connection conexion = ConexionBD.getConnection();
    PreparedStatement ps = conexion.prepareStatement(
            "INSERT INTO curso (id_tipo, codigo, duracion_horas, cupo_maximo)"
            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)");
    asignarParametros(ps, curso);
    ps.executeQuery();
    try {
    } catch (SQLException e) {
        e.printStackTrace();
    }
}
```

## Ejercicio 5 · ¿Qué tipo de `setNull`?

Indica el `Types` para dejar en `NULL` cada columna:

1. `entidad_certificadora VARCHAR(100)`
2. `inscritos INT`
3. `evaluacion_al_dia BOOLEAN`
4. `volumen_maceta_litros DECIMAL(6,2)`
5. `dias_en_cartelera INT`

## Ejercicio 6 · Diagnóstico

Para cada síntoma, di la causa más probable y **en qué método** está:

1. Al reabrir, todos los cursos libres aparecen bien, pero CERT-01 dice Diploma «No».
2. Al presionar Guardar cambios aparece «No se pudo actualizar: no existe el curso con id 0.»
3. Al registrar LIB-01 aparece «No se pudo insertar el curso LIB-01.» y la causa dice `No value specified for parameter 5`.
4. La ventana dice «Error al leer la información: No se pudieron obtener los cursos de la base de datos.» apenas abre, y en Workbench la tabla existe.
5. Al registrar CERT-01 la causa dice `Check constraint 'ck_curso_cupo_maximo' is violated`, pero el cupo era 25.

<div class="pb"></div>

## Ejercicio 7 · Mapa de parámetros de un caso nuevo

Una agencia registra **excursiones**. Script:

```sql
CREATE TABLE excursion (
    id              INT           NOT NULL AUTO_INCREMENT,
    id_tipo         INT           NOT NULL,   -- 1 Trekking, 2 Kayak
    nombre          VARCHAR(80)   NOT NULL,
    cupos           INT           NOT NULL,
    precio_base     INT           NOT NULL,
    dificultad      VARCHAR(20)   NULL,       -- solo trekking
    km              DECIMAL(5,1)  NULL,       -- solo trekking
    con_traje       BOOLEAN       NULL,       -- solo kayak
    confirmada      BOOLEAN       NULL,       -- solo kayak
    ...
```

Modelo:

```java
public Trekking(String nombre, int cupos, int precioBase,
                String dificultad, double km)
public Kayak(String nombre, int cupos, int precioBase, boolean conTraje)
// Confirmable (la implementa Kayak): estaConfirmada() / confirmar()
```

**Pide:**

1. El mapa de parámetros (tabla `?` / columna / Trekking / Kayak).
2. ¿Cuántos `?` tiene el `INSERT`? ¿En qué `?` va el `id` del `UPDATE`?
3. ¿Qué subclase necesita una variable auxiliar en `crearExcursion`? ¿Por qué?

> ⚠️ Este caso es **inventado** para practicar. No es el caso Excursiones real del repositorio.

## Ejercicio 8 · Escribe desde cero

Con el caso del ejercicio 7, escribe:

1. `crearExcursion(ResultSet rs)`.
2. `asignarParametros(PreparedStatement ps, Excursion e)`.
3. `eliminar(int id)` completo.

<div class="pb"></div>

## Ejercicio 9 · ¿Compila?

Para cada fragmento, di si compila. Si no, ¿por qué?

```java
// (a) dentro de CursoDAOMySQL
@Override
public void eliminar(int id) throws SQLException { ... }
```

```java
// (b) dentro de asignarParametros
ps.setString(5, curso.getEntidadCertificadora());
```

```java
// (c) dentro de crearCurso, que declara throws SQLException
int tipo = rs.getInt("id_tipo");
```

```java
// (d)
int filas;
try (...) {
    filas = ps.executeUpdate();
} catch (SQLException e) {
    System.out.println("Error");
}
if (filas == 0) { ... }
```

## Ejercicio 10 · Verdadero o falso

1. `PersistenciaException` de la EA3 es *unchecked*.
2. El `INSERT` debe incluir la columna `id`.
3. `rs.getInt("inscritos")` devuelve `null` si la columna es `NULL`.
4. En `try (A; B; C)` los recursos se cierran en el orden C, B, A.
5. `"... WHERE codigo = '" + codigo + "'"` está permitido si el código viene de un objeto, no del usuario.
6. Un `DELETE` con un `id` que no existe lanza `SQLException`.
7. Los `?` se numeran desde 0.
8. `ConexionBD.getConnection()` devuelve siempre la misma conexión.
9. Puedes llamar `ps.setX` en cualquier orden, siempre que cada `?` reciba un valor.
10. Si olvidas el conector en el `pom.xml`, el proyecto no compila.

<div class="pb"></div>

## Ejercicio 11 · Mensajes

Escribe el mensaje de `PersistenciaException` que corresponde, y si lleva causa o no:

1. Falla el `SELECT` de `obtenerTodos`.
2. Falla el `INSERT` de la planta «Rosal».
3. `actualizar` cambia 0 filas para la función con id 7.
4. Falla la conexión al eliminar la planta con id 3.

## Ejercicio 12 · Explica con tus palabras

1. ¿Por qué el DAO no puede dejar escapar `SQLException`?
2. ¿Por qué `insertar` y `actualizar` comparten `asignarParametros`?
3. ¿Por qué el diploma no se pasa en el constructor y cómo se recupera al leer?
4. ¿Qué gana el controlador al usar `CursoDAO` en vez de `CursoDAOMySQL` como tipo del atributo?

# <a id="m14"></a>Módulo 14 · Soluciones

## Solución 1

**(c) → (b) → (e) → (d) → (a).** Conector, datos de conexión, probar, esqueleto, asignar. El esqueleto va antes que el controlador porque el `new CursoDAOMySQL()` no compila si la clase no existe.

## Solución 2

1. `executeQuery` → `ResultSet`.
2. `executeUpdate` → `int` (filas borradas).
3. `executeUpdate` → `int` (1 si insertó).
4. `executeUpdate` → `int` (filas actualizadas).

## Solución 3

`PersistenciaException` · `getConnection` · `prepareStatement` · `executeQuery` · `next` · `SQLException` · `e`.

<div class="pb"></div>

## Solución 4

1. La firma dice `throws SQLException`: **no compila** con la interfaz. Debe ser `throws PersistenciaException`.
2. Falta el `@Override` (no rompe, pero se espera).
3. La conexión y el `PreparedStatement` están **fuera** del `try (...)`: no se cierran.
4. El SQL tiene 4 columnas y **8** `?`. Además falta un espacio: `cupo_maximo)VALUES` (en este caso MySQL lo tolera, pero es mala práctica).
5. `executeQuery()` es para `SELECT`. Un `INSERT` usa `executeUpdate()`.
6. El `catch` hace `printStackTrace()` y no lanza `PersistenciaException`. Además el `try` está vacío.

Versión correcta: ver Módulo 9, paso 2.7.

## Solución 5

1. `Types.VARCHAR` · 2. `Types.INTEGER` · 3. `Types.BOOLEAN` · 4. `Types.DECIMAL` · 5. `Types.INTEGER`.

## Solución 6

1. Falta `if (rs.getBoolean("diploma_emitido")) certificado.emitirDiploma();` en **`crearCurso`**.
2. Falta `curso.setId(rs.getInt("id"));` en **`crearCurso`**.
3. En la rama de `CursoLibre` de **`asignarParametros`** falta `ps.setNull(5, Types.VARCHAR)`.
4. Una columna mal escrita en **`SQL_SELECT`**, o un espacio que falta entre pedazos. Mira la causa.
5. Los `?` 3 y 4 cruzados, o el cupo en otro `?`, en **`asignarParametros`**. Revisa el mapa.

<div class="pb"></div>

## Solución 7

1. Mapa:

| ? | Columna | Trekking | Kayak |
|:---:|---|---|---|
| 1 | `id_tipo` | `TIPO_TREKKING` (1) | `TIPO_KAYAK` (2) |
| 2 | `nombre` | `getNombre()` | `getNombre()` |
| 3 | `cupos` | `getCupos()` | `getCupos()` |
| 4 | `precio_base` | `getPrecioBase()` | `getPrecioBase()` |
| 5 | `dificultad` | `getDificultad()` | `setNull(VARCHAR)` |
| 6 | `km` | `setDouble(getKm())` | `setNull(DECIMAL)` |
| 7 | `con_traje` | `setNull(BOOLEAN)` | `isConTraje()` |
| 8 | `confirmada` | `setNull(BOOLEAN)` | `estaConfirmada()` |

2. **8** `?` en el `INSERT`. El `id` del `UPDATE` va en el `?` **9**.
3. **Kayak**, porque `confirmar()` es de `Kayak` (de la interfaz `Confirmable`). Para llamarlo se necesita una variable de tipo `Kayak`, no `Excursion`.

## Solución 8

```java
private Excursion crearExcursion(ResultSet rs) throws SQLException {
    Excursion excursion;
    if (rs.getInt("id_tipo") == TIPO_TREKKING) {
        excursion = new Trekking(
                rs.getString("nombre"),
                rs.getInt("cupos"),
                rs.getInt("precio_base"),
                rs.getString("dificultad"),
                rs.getDouble("km"));
    } else {
        Kayak kayak = new Kayak(
                rs.getString("nombre"),
                rs.getInt("cupos"),
                rs.getInt("precio_base"),
                rs.getBoolean("con_traje"));
        if (rs.getBoolean("confirmada")) {
            kayak.confirmar();
        }
        excursion = kayak;
    }
    excursion.setId(rs.getInt("id"));
    return excursion;
}
```

<div class="pb"></div>

```java
private void asignarParametros(PreparedStatement ps, Excursion e)
        throws SQLException {
    ps.setString(2, e.getNombre());
    ps.setInt(3, e.getCupos());
    ps.setInt(4, e.getPrecioBase());
    if (e instanceof Trekking trekking) {
        ps.setInt(1, TIPO_TREKKING);
        ps.setString(5, trekking.getDificultad());
        ps.setDouble(6, trekking.getKm());
        ps.setNull(7, Types.BOOLEAN);
        ps.setNull(8, Types.BOOLEAN);
    } else if (e instanceof Kayak kayak) {
        ps.setInt(1, TIPO_KAYAK);
        ps.setNull(5, Types.VARCHAR);
        ps.setNull(6, Types.DECIMAL);
        ps.setBoolean(7, kayak.isConTraje());
        ps.setBoolean(8, kayak.estaConfirmada());
    }
}
```

```java
@Override
public void eliminar(int id) throws PersistenciaException {
    int filas;
    try (Connection conexion = ConexionBD.getConnection();
         PreparedStatement ps = conexion.prepareStatement(SQL_DELETE)) {
        ps.setInt(1, id);
        filas = ps.executeUpdate();
    } catch (SQLException ex) {
        throw new PersistenciaException(
                "No se pudo eliminar la excursión con id " + id + ".", ex);
    }
    if (filas == 0) {
        throw new PersistenciaException(
                "No se pudo eliminar: no existe la excursión con id "
                + id + ".");
    }
}
```

> ⚠️ En `asignarParametros` el parámetro se llama `e`. Si en otro método usas `catch (SQLException e)`, no choca, pero en un mismo método no puedes tener dos `e`. Por eso en `eliminar` el `catch` usa `ex`.

<div class="pb"></div>

## Solución 9

- **(a) No compila.** La interfaz no declara `SQLException`, y un método que implementa la interfaz no puede agregar excepciones *checked*.
- **(b) No compila.** `curso` es de tipo `Curso`, que no tiene `getEntidadCertificadora()`. Hay que usar la variable del `instanceof`.
- **(c) Compila.** `getInt` lanza `SQLException`, pero el método la declara.
- **(d) No compila.** Como el `catch` no lanza nada, el programa puede llegar al `if` sin que `filas` tenga valor: «variable filas might not have been initialized». Además `System.out.println` no cumple el enunciado.

## Solución 10

1. **F.** Hereda de `Exception`: es *checked*.
2. **F.** El `id` lo genera MySQL (`AUTO_INCREMENT`).
3. **F.** Devuelve `0`. `getInt` devuelve un `int`, que no puede ser `null`.
4. **V.**
5. **F.** Ningún valor se concatena. Siempre `?`.
6. **F.** Devuelve 0 filas. Por eso se revisa `filas == 0`.
7. **F.** Desde 1.
8. **F.** Cada llamado abre una conexión nueva.
9. **V.**
10. **F.** Compila igual (el código solo usa `java.sql`). Falla al ejecutar: `No suitable driver found`.

## Solución 11

1. `"No se pudieron obtener los cursos de la base de datos."` · **con** causa (`e`).
2. `"No se pudo insertar la planta Rosal."` · **con** causa.
3. `"No se pudo actualizar: no existe la función con id 7."` · **sin** causa (no hubo `SQLException`).
4. `"No se pudo eliminar la planta con id 3."` · **con** causa.

## Solución 12 (ideas que deben aparecer)

1. Porque la interfaz `CursoDAO` solo declara `PersistenciaException`, y además el controlador solo sabe manejar esa. El DAO traduce el error técnico a uno de la aplicación.
2. Porque ambos envían las mismas columnas en el mismo orden (1 a 8). El `UPDATE` solo agrega el `id` en el `?` 9.
3. Porque el modelo define que un curso nuevo parte sin diploma y se emite con `emitirDiploma()`. Al leer, si `diploma_emitido` es `true`, se llama a ese método.
4. Independencia del motor: puede cambiar a otra implementación con solo cambiar el `new`. Además, el controlador no puede usar nada específico de MySQL.

# <a id="m15"></a>Módulo 15 · Plantilla para memorizar y checklist

## La plantilla del DAO

Cambia `Xxx`, `xxx`, las columnas y los mensajes. **Todo lo demás es igual en cualquier caso.**

```java
public class XxxDAOMySQL implements XxxDAO {

    private static final int TIPO_A = 1;
    private static final int TIPO_B = 2;

    private static final String SQL_SELECT =
            "SELECT id, id_tipo, <comunes>, <de A>, <de B> "
            + "FROM tabla ORDER BY id";
    private static final String SQL_INSERT =
            "INSERT INTO tabla (id_tipo, <comunes>, <de A>, <de B>) "
            + "VALUES (?, ?, ...)";                      // N signos ?
    private static final String SQL_UPDATE =
            "UPDATE tabla SET id_tipo = ?, <col> = ?, ... "
            + "WHERE id = ?";                            // id en N + 1
    private static final String SQL_DELETE =
            "DELETE FROM tabla WHERE id = ?";
```

<div class="pb"></div>

```java
    @Override
    public List<Xxx> obtenerTodos() throws PersistenciaException {
        List<Xxx> lista = new ArrayList<>();
        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(SQL_SELECT);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(crearXxx(rs));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudieron obtener ...", e);
        }
        return lista;
    }

    @Override
    public void insertar(Xxx x) throws PersistenciaException {
        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(SQL_INSERT)) {
            asignarParametros(ps, x);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo insertar ...", e);
        }
    }

    @Override
    public void actualizar(Xxx x) throws PersistenciaException {
        int filas;
        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(SQL_UPDATE)) {
            asignarParametros(ps, x);
            ps.setInt(N + 1, x.getId());
            filas = ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo actualizar ...", e);
        }
        if (filas == 0) {
            throw new PersistenciaException("No se pudo actualizar: no existe ...");
        }
    }
```

<div class="pb"></div>

```java
    @Override
    public void eliminar(int id) throws PersistenciaException {
        int filas;
        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(SQL_DELETE)) {
            ps.setInt(1, id);
            filas = ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo eliminar ...", e);
        }
        if (filas == 0) {
            throw new PersistenciaException("No se pudo eliminar: no existe ...");
        }
    }

    private Xxx crearXxx(ResultSet rs) throws SQLException {
        Xxx x;
        if (rs.getInt("id_tipo") == TIPO_A) {
            x = new A(<comunes>, <de A>);           // orden del constructor
        } else {
            B b = new B(<comunes>, <de B>);
            if (rs.getBoolean("<dato marcado>")) {
                b.marcar();                         // si el dato es de B
            }
            x = b;
        }
        x.setId(rs.getInt("id"));
        return x;
    }

    private void asignarParametros(PreparedStatement ps, Xxx x)
            throws SQLException {
        ps.setXxx(2, x.getComun1());       // comunes: 2, 3, 4 ...
        if (x instanceof A a) {
            ps.setInt(1, TIPO_A);
            // propios de A con setX, los de B con setNull
        } else if (x instanceof B b) {
            ps.setInt(1, TIPO_B);
            // los de A con setNull, propios de B con setX
        }
    }
}
```

<div class="pb"></div>

## Las 10 reglas de oro

> 🧠 **Para memorizar.**
> 1. Conexión, `PreparedStatement` y `ResultSet` **dentro** del `try (...)`.
> 2. Todo valor con `?` y `setXxx`. Los `?` cuentan desde **1**.
> 3. `catch (SQLException e)` → `throw new PersistenciaException("No se pudo <operación> ...", e)`.
> 4. Nunca `printStackTrace` ni `System.out` en el DAO.
> 5. `SELECT` → `executeQuery`. Lo demás → `executeUpdate`.
> 6. El `INSERT` **no** lleva `id`.
> 7. `INSERT` y `UPDATE` con las columnas en **el mismo orden**; el `id` va al final del `UPDATE`.
> 8. Las columnas del otro tipo, con `setNull(n, Types.X)`.
> 9. Al leer: `id_tipo` decide la subclase; marcar el dato de la interfaz si viene `true`; `setId` al final.
> 10. `actualizar` y `eliminar` revisan `filas == 0`.

## Checklist del día de la prueba

**Antes de programar (10 min)**

- [ ] Leí el enunciado completo, incluidos los datos de prueba.
- [ ] Ejecuté el script y anoté tabla, columnas, tipos e `id_tipo`.
- [ ] Anoté los constructores y getters de las subclases.
- [ ] Identifiqué el dato que se «marca» y en qué subclase está.
- [ ] Pregunté usuario y clave de MySQL del laboratorio.

**Fase 1**

- [ ] Conector en el `pom.xml` y Maven recargado.
- [ ] `ConexionBD` completa; el `main` dice «Conexión OK».
- [ ] Esqueleto del DAO compila.
- [ ] `dao = new XxxDAOMySQL()` en el controlador; la ventana dice «Operación no implementada».

<div class="pb"></div>

**Fase 2**

- [ ] Mapa de parámetros en papel.
- [ ] `obtenerTodos` + `crearXxx`: la ventana abre sin error.
- [ ] `insertar` + `asignarParametros`: los datos de prueba se registran con los valores correctos.
- [ ] Cerré y reabrí: los datos siguen, y el dato marcado se ve bien.

**Fase 3**

- [ ] `actualizar`: la edición del enunciado da el valor esperado.
- [ ] `eliminar`: el registro desaparece y no vuelve al reabrir.

**Verificación y entrega**

- [ ] Sin MySQL, la ventana avisa y no se cae.
- [ ] `SELECT * FROM tabla;` coincide con la ventana (incluidos los `NULL` y el dato marcado).
- [ ] Ningún SQL concatena valores. Ningún `printStackTrace`.
- [ ] Mensajes del DAO dicen qué operación falló (si los cambié para depurar, los devolví).
- [ ] Proyecto completo en un ZIP con mi nombre (`Nombre_Apellido_Apellido.zip`), subido a AVA antes del minuto 80.

> ✅ Si marcaste todo, la prueba está completa. ¡Éxito!
