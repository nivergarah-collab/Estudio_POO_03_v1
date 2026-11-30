<div style="text-align:center;padding-top:40px;">

<div style="font-size:13px;letter-spacing:3px;color:#5a6b7d;">DSY1102 · PROGRAMACIÓN ORIENTADA A OBJETOS · EA3</div>

<div style="font-size:34px;font-weight:bold;color:#1f3a5f;margin-top:18px;">Manual de solución</div>

<div style="font-size:24px;color:#1f3a5f;margin-top:6px;">ej05 · Cine Horizonte</div>

<div style="font-size:14px;color:#5a6b7d;margin-top:14px;">Aplicación JavaFX + MySQL con patrón DAO · 3 fases</div>

</div>

<div style="margin-top:46px;"></div>

**Cómo leer este manual.** Es un instructivo de armado: dice qué hacer, en qué archivo y en qué orden, y muestra cómo debe quedar cada pieza. No explica la teoría. Cada fase empieza en una página nueva y termina con una verificación que se puede ejecutar.

| Símbolo | Color | Significado |
|:---:|---|---|
| ✅ | Verde | **Verificación.** Prueba que el paso quedó bien antes de seguir. |
| 👁️ | Azul | **Revisar.** Algo que hay que mirar o comprobar antes de escribir código. |
| ⚠️ | Ámbar | **Atención.** Detalle fácil de pasar por alto o error frecuente. |
| ❌ | Rojo | **Prohibido.** Lo que el enunciado no permite. |
| 🔒 | Gris | **No modificar.** Archivos o partes que se entregan cerrados. |

| Rama del repositorio | Desde dónde se parte |
|---|---|
| `ej05-peliculas_base` | Fase 0: el proyecto del docente, sin cambios. |
| `ej05-PEL_Paso02` | Fase 1 resuelta. Se desarrolla la fase 2. |
| `ej05-PEL_Paso03` | Fases 1 y 2 resueltas. Se desarrolla la fase 3. |
| `ej05-peliculas_solucion` | Las 3 fases resueltas, con tres versiones de comentarios. |
| `ej05-peliculas_practice` | Copia de la base para subir el avance propio. |

<div style="page-break-before: always;"></div>

## Índice

<div style="font-size:15px;line-height:2;">

**[Fase 0 · Punto de partida](#fase-0)**
&nbsp;&nbsp;&nbsp;&nbsp;[0.1 Crear la base de datos](#p-0-1) · [0.2 Reconocer el proyecto](#p-0-2) · [0.3 Ejecutar la base](#p-0-3)

**[Fase 1 · Configuración, conexión e integración](#fase-1)**
&nbsp;&nbsp;&nbsp;&nbsp;[1.1 Conector en el pom.xml](#p-1-1) · [1.2 ConexionBD](#p-1-2) · [1.3 Esqueleto del DAO](#p-1-3)
&nbsp;&nbsp;&nbsp;&nbsp;[1.4 Asignar el DAO](#p-1-4) · [1.5 Verificación](#p-1-5)

**[Fase 2 · Lectura e inserción](#fase-2)**
&nbsp;&nbsp;&nbsp;&nbsp;[Piezas comunes del DAO](#p-2-0) · [2.1 obtenerTodos](#p-2-1) · [2.2 insertar](#p-2-2) · [2.3 Verificación](#p-2-3)

**[Fase 3 · Actualización y eliminación](#fase-3)**
&nbsp;&nbsp;&nbsp;&nbsp;[3.1 actualizar](#p-3-1) · [3.2 eliminar](#p-3-2) · [3.3 Verificación final](#p-3-3)

**[Anexo · Mapa rápido de errores](#anexo-b)**

</div>

<div style="margin-top:28px;"></div>

| Fase | Archivos, en orden | Resultado al terminar |
|---|---|---|
| 0 | (ninguno) | La ventana abre y avisa que falta el DAO. |
| 1 | `pom.xml` → `ConexionBD` → `FuncionDAOMySQL` (nuevo) → `MainController` | «Conexión OK» y la ventana informa «Operación no implementada». |
| 2 | `FuncionDAOMySQL` | Se registran funciones y se ven al reabrir. |
| 3 | `FuncionDAOMySQL` | Editar y eliminar funcionan; se cumple toda la verificación del enunciado. |

<div style="page-break-before: always;"></div>

<a id="fase-0"></a>

## Fase 0 · Punto de partida

<div style="background:#1f3a5f;color:#ffffff;padding:12px 16px;border-radius:6px;margin:8px 0 14px 0;font-size:13.5px;">
<b>Rama:</b> ej05-peliculas_base &nbsp;·&nbsp; <b>Archivos:</b> ninguno &nbsp;·&nbsp; <b>Resultado:</b> base de datos creada y ventana abierta sin DAO
</div>

<a id="p-0-1"></a>

### 0.1 Crear la base de datos

1. En MySQL (Workbench o consola), ejecutar `scripts/peliculas_mysql.sql` completo.

<div style="border-left:5px solid #1565c0;background:#e8f1fb;padding:8px 14px;margin:10px 0;border-radius:4px;">

👁️ **Revisar** las tablas del script: `tipo_funcion` (1 = Función regular, 2 = Función popular) y `funcion`, que guarda ambos tipos; cada fila usa solo las columnas de su tipo y deja las otras en `NULL`.

</div>

| Columna de `funcion` | Función regular | Función popular |
|---|:---:|:---:|
| `id` (AUTO_INCREMENT) | MySQL | MySQL |
| `id_tipo` (FK a `tipo_funcion`) | **1** | **2** |
| `pelicula`, `duracion_min`, `entradas` | ✔ | ✔ |
| `sala`, `es_3d` | ✔ | NULL |
| `distribuidora`, `dias_en_cartelera`, `reembolsada` | NULL | ✔ |

<a id="p-0-2"></a>

### 0.2 Reconocer el proyecto

| Archivo | Qué se hace |
|---|---|
| `pom.xml` | Conector JDBC (fase 1). |
| `conexion/ConexionBD.java` | Datos de conexión (fase 1). |
| `dao/FuncionDAOMySQL.java` | **Crear** (fases 1, 2 y 3). |
| `controller/MainController.java` | Cambiar una línea (fase 1). |
| Modelo, `FuncionDAO`, `PersistenciaException`, `Launcher`, `App`, vista y scripts | 🔒 **No modificar.** |

<div style="break-inside: avoid;">

<a id="p-0-3"></a>

### 0.3 Ejecutar la base

1. Ejecutar `Launcher` (o `mvn javafx:run`).

<table style="width:100%;border:none;margin:8px 0;"><tr>
<td style="width:68%;border:none;padding:0 10px 0 0;vertical-align:middle;"><div style="border-left:5px solid #2e7d32;background:#edf7ee;padding:8px 12px;border-radius:4px;">✅ <b>Verificación.</b> La ventana abre con la tabla vacía y el área de mensajes dice «Aún no hay una implementación de FuncionDAO asignada en MainController».</div></td>
<td style="width:32%;border:none;padding:0;vertical-align:middle;"><img src="img/pel_fase0.png" width="100%" /></td>
</tr></table>

</div>

<div style="page-break-before: always;"></div>

<a id="fase-1"></a>

## Fase 1 · Configuración, conexión e integración

<div style="background:#1f3a5f;color:#ffffff;padding:12px 16px;border-radius:6px;margin:8px 0 14px 0;font-size:13.5px;">
<b>Parte de:</b> fase 0 &nbsp;·&nbsp; <b>Archivos:</b> pom.xml → ConexionBD → FuncionDAOMySQL → MainController &nbsp;·&nbsp; <b>Resultado:</b> conexión probada y DAO conectado a la ventana
</div>

<a id="p-1-1"></a>

### 1.1 Conector en el pom.xml

1. Bajo el comentario `EA3` del `pom.xml`, agregar la dependencia.
2. Recargar el proyecto Maven.

```xml
<dependency>
    <groupId>com.mysql</groupId>
    <artifactId>mysql-connector-j</artifactId>
    <version>9.1.0</version>
</dependency>
```

<div style="border-left:5px solid #2e7d32;background:#edf7ee;padding:8px 14px;margin:10px 0;border-radius:4px;">

✅ **Verificación.** `mysql-connector-j` aparece en las dependencias del proyecto y el proyecto compila.

</div>

<a id="p-1-2"></a>

### 1.2 ConexionBD: datos y prueba de conexión

1. Completar las tres constantes.
2. Agregar un `main` de prueba al final de la clase.
3. Ejecutar `ConexionBD` como programa.

```java
private static final String URL = "jdbc:mysql://localhost:3306/peliculas";
private static final String USUARIO = "root";
private static final String CLAVE = "root";
```

```java
// Prueba de conexión
public static void main(String[] args) {
    try (Connection conexion = getConnection()) {
        System.out.println("Conexión OK: " + conexion.getMetaData().getURL());
    } catch (SQLException e) {
        System.out.println("Error de conexión: " + e.getMessage());
    }
}
```

<div style="border-left:5px solid #b26a00;background:#fff6e5;padding:8px 14px;margin:10px 0;border-radius:4px;">

⚠️ **Atención.** Usuario y clave son los del MySQL del equipo o del laboratorio; cambiarlos si son otros.

</div>

<div style="border-left:5px solid #c62828;background:#fdecea;padding:8px 14px;margin:10px 0;border-radius:4px;">

❌ **Prohibido.** Escribir la URL, el usuario o la clave en cualquier otra clase.

</div>

<div style="border-left:5px solid #2e7d32;background:#edf7ee;padding:8px 14px;margin:10px 0;border-radius:4px;">

✅ **Verificación.** La consola muestra `Conexión OK: jdbc:mysql://localhost:3306/peliculas`. Si muestra un error, ver el [Anexo](#anexo-b).

</div>

<a id="p-1-3"></a>

### 1.3 Esqueleto del DAO

1. Crear `dao/FuncionDAOMySQL.java`, que implementa `FuncionDAO`.
2. Implementar los cuatro métodos lanzando `PersistenciaException`.

```java
public class FuncionDAOMySQL implements FuncionDAO {
    @Override
    public List<Funcion> obtenerTodos() throws PersistenciaException {
        throw new PersistenciaException("Operación no implementada");
    }
    @Override
    public void insertar(Funcion funcion) throws PersistenciaException {
        throw new PersistenciaException("Operación no implementada");
    }
    @Override
    public void actualizar(Funcion funcion) throws PersistenciaException {
        throw new PersistenciaException("Operación no implementada");
    }
    @Override
    public void eliminar(int id) throws PersistenciaException {
        throw new PersistenciaException("Operación no implementada");
    }
}
```

<div style="border-left:5px solid #2e7d32;background:#edf7ee;padding:8px 14px;margin:10px 0;border-radius:4px;">

✅ **Verificación.** El proyecto compila.

</div>

<a id="p-1-4"></a>

### 1.4 Asignar el DAO en MainController

1. En la línea marcada `EA3`, reemplazar `null` por la implementación.
2. Importar `cl.duoc.peliculas.dao.FuncionDAOMySQL`.

```java
private final FuncionDAO dao = new FuncionDAOMySQL();
```

<div style="border-left:5px solid #616161;background:#f2f2f2;padding:8px 14px;margin:10px 0;border-radius:4px;">

🔒 **No modificar** nada más del controlador. El controlador no lleva SQL ni datos de conexión.

</div>

<div style="break-inside: avoid;">

<a id="p-1-5"></a>

### 1.5 Verificación de la fase

1. Ejecutar `Launcher`.

<table style="width:100%;border:none;margin:8px 0;"><tr>
<td style="width:48%;border:none;padding:0 10px 0 0;vertical-align:middle;"><div style="border-left:5px solid #2e7d32;background:#edf7ee;padding:8px 12px;border-radius:4px;">✅ <b>Verificación.</b> La ventana abre y el área de mensajes dice «Error al leer la información: Operación no implementada». Esto confirma que la ventana ya usa <code>FuncionDAOMySQL</code>.</div></td>
<td style="width:52%;border:none;padding:0;vertical-align:middle;"><img src="img/pel_fase1.png" width="100%" /></td>
</tr></table>

</div>

<div style="page-break-before: always;"></div>

<a id="fase-2"></a>

## Fase 2 · Lectura e inserción

<div style="background:#1f3a5f;color:#ffffff;padding:12px 16px;border-radius:6px;margin:8px 0 14px 0;font-size:13.5px;">
<b>Parte de:</b> ej05-PEL_Paso02 &nbsp;·&nbsp; <b>Archivo:</b> FuncionDAOMySQL &nbsp;·&nbsp; <b>Resultado:</b> la tabla muestra lo almacenado y se registran funciones
</div>

<a id="p-2-0"></a>

### Piezas comunes del DAO

Todas las operaciones de esta fase y de la siguiente siguen el mismo **patrón DAO**:

```java
try (Connection conexion = ConexionBD.getConnection();
     PreparedStatement ps = conexion.prepareStatement(SQL_...)) {
    // asignar los ? y ejecutar
} catch (SQLException e) {
    throw new PersistenciaException("No se pudo <operación> ...", e);
}
```

<div style="border-left:5px solid #c62828;background:#fdecea;padding:8px 14px;margin:10px 0;border-radius:4px;">

❌ **Prohibido.** Armar SQL concatenando valores (`"... WHERE id = " + id`). Cada valor va con un `?`.

</div>

<div style="border-left:5px solid #b26a00;background:#fff6e5;padding:8px 14px;margin:10px 0;border-radius:4px;">

⚠️ **Atención.** El `try (...)` cierra la conexión, el `PreparedStatement` y el `ResultSet` incluso si hay error. Nunca usar `printStackTrace`: el error llega a la ventana como `PersistenciaException`.

</div>

**Mapa de parámetros.** `SQL_INSERT` y `SQL_UPDATE` usan las mismas 9 columnas en el mismo orden:

| ? | Columna | Función regular | Función popular |
|:---:|---|---|---|
| 1 | `id_tipo` | `TIPO_REGULAR` (1) | `TIPO_POPULAR` (2) |
| 2 | `pelicula` | `getPelicula()` | `getPelicula()` |
| 3 | `duracion_min` | `getDuracionMin()` | `getDuracionMin()` |
| 4 | `entradas` | `getEntradas()` | `getEntradas()` |
| 5 | `sala` | `getSala()` | `setNull` |
| 6 | `es_3d` | `isEs3D()` | `setNull` |
| 7 | `distribuidora` | `setNull` | `getDistribuidora()` |
| 8 | `dias_en_cartelera` | `setNull` | `getDiasEnCartelera()` |
| 9 | `reembolsada` | `setNull` | `estaReembolsada()` |

<div style="page-break-before: always;"></div>

<a id="p-2-1"></a>

### 2.1 obtenerTodos

1. Declarar las constantes de tipo y `SQL_SELECT`.

```java
private static final int TIPO_REGULAR = 1;
private static final int TIPO_POPULAR = 2;

private static final String SQL_SELECT =
        "SELECT id, id_tipo, pelicula, duracion_min, entradas, sala, es_3d, "
        + "distribuidora, dias_en_cartelera, reembolsada FROM funcion ORDER BY id";
```

2. Implementar `obtenerTodos` con el patrón DAO, recorriendo el `ResultSet`.

```java
@Override
public List<Funcion> obtenerTodos() throws PersistenciaException {
    List<Funcion> funciones = new ArrayList<>();
    try (Connection conexion = ConexionBD.getConnection();
         PreparedStatement ps = conexion.prepareStatement(SQL_SELECT);
         ResultSet rs = ps.executeQuery()) {
        while (rs.next()) {
            funciones.add(crearFuncion(rs));
        }
    } catch (SQLException e) {
        throw new PersistenciaException(
                "No se pudieron obtener las funciones de la base de datos.", e);
    }
    return funciones;
}
```

3. Crear el método de apoyo `crearFuncion`: `id_tipo` decide la subclase.

```java
private Funcion crearFuncion(ResultSet rs) throws SQLException {
    Funcion funcion;
    if (rs.getInt("id_tipo") == TIPO_REGULAR) {
        funcion = new FuncionRegular(
                rs.getString("pelicula"),
                rs.getInt("duracion_min"),
                rs.getInt("entradas"),
                rs.getString("sala"),
                rs.getBoolean("es_3d"));
    } else {
        FuncionPopular popular = new FuncionPopular(
                rs.getString("pelicula"),
                rs.getInt("duracion_min"),
                rs.getInt("entradas"),
                rs.getString("distribuidora"),
                rs.getInt("dias_en_cartelera"));
        if (rs.getBoolean("reembolsada")) {
            popular.marcarReembolsada();
        }
        funcion = popular;
    }
    funcion.setId(rs.getInt("id"));
    return funcion;
}
```

<div style="border-left:5px solid #b26a00;background:#fff6e5;padding:8px 14px;margin:10px 0;border-radius:4px;">

⚠️ **Atención.** Los constructores no reciben el `id` ni el reembolso. El `id` se asigna después con `setId` (sin él, editar y eliminar no encuentran la fila). El reembolso se registra con `marcarReembolsada()` solo si la fila lo tiene en `true`: toda `FuncionPopular` nueva parte sin reembolso.

</div>

<div style="border-left:5px solid #2e7d32;background:#edf7ee;padding:8px 14px;margin:10px 0;border-radius:4px;">

✅ **Verificación.** La ventana abre con la tabla vacía y **sin** mensaje de error. Registrar todavía responde «Operación no implementada».

</div>

<a id="p-2-2"></a>

### 2.2 insertar

1. Declarar `SQL_INSERT`. El `id` no se envía: lo genera MySQL.

```java
private static final String SQL_INSERT =
        "INSERT INTO funcion (id_tipo, pelicula, duracion_min, entradas, sala, "
        + "es_3d, distribuidora, dias_en_cartelera, "
        + "reembolsada) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
```

2. Crear el método de apoyo `asignarParametros`, siguiendo el **mapa de parámetros**.

```java
private void asignarParametros(PreparedStatement ps, Funcion funcion)
        throws SQLException {
    ps.setString(2, funcion.getPelicula());
    ps.setInt(3, funcion.getDuracionMin());
    ps.setInt(4, funcion.getEntradas());
    if (funcion instanceof FuncionRegular regular) {
        ps.setInt(1, TIPO_REGULAR);
        ps.setString(5, regular.getSala());
        ps.setBoolean(6, regular.isEs3D());
        ps.setNull(7, Types.VARCHAR);
        ps.setNull(8, Types.INTEGER);
        ps.setNull(9, Types.BOOLEAN);
    } else if (funcion instanceof FuncionPopular popular) {
        ps.setInt(1, TIPO_POPULAR);
        ps.setNull(5, Types.VARCHAR);
        ps.setNull(6, Types.BOOLEAN);
        ps.setString(7, popular.getDistribuidora());
        ps.setInt(8, popular.getDiasEnCartelera());
        ps.setBoolean(9, popular.estaReembolsada());
    }
}
```

3. Implementar `insertar` con el patrón DAO.

```java
@Override
public void insertar(Funcion funcion) throws PersistenciaException {
    try (Connection conexion = ConexionBD.getConnection();
         PreparedStatement ps = conexion.prepareStatement(SQL_INSERT)) {
        asignarParametros(ps, funcion);
        ps.executeUpdate();
    } catch (SQLException e) {
        throw new PersistenciaException(
                "No se pudo insertar la función " + funcion.getPelicula() + ".", e);
    }
}
```

<div style="border-left:5px solid #b26a00;background:#fff6e5;padding:8px 14px;margin:10px 0;border-radius:4px;">

⚠️ **Atención.** Las columnas del otro tipo se envían con `setNull`, no con 0 ni `false`: el esquema espera `NULL` en las columnas que no son del tipo y la tabla debe contener exactamente lo que muestra la ventana.

</div>

<div style="break-inside: avoid;">

<a id="p-2-3"></a>

### 2.3 Verificación de la fase

1. Registrar desde la ventana los datos de prueba.

| Tipo | Película | Duración | Entradas | Datos específicos | Precio |
|---|---|:---:|:---:|---|---|
| Regular | El Faro Dormido | 120 min | 40 | Sala 1 · 3D sí | $7.800 |
| Regular | Ciudad de Cristal | 95 min | 25 | Sala 3 · 3D no | $6.500 |
| Popular | Verano Eterno | 105 min | 60 | Andes Films · 45 días · Reembolsada sí | $3.600 |
| Popular | La Última Estación | 130 min | 30 | Pampa Cine · 10 días · Reembolsada no | $4.800 |

2. Cerrar y volver a abrir la aplicación.

<table style="width:100%;border:none;margin:8px 0;"><tr>
<td style="width:48%;border:none;padding:0 10px 0 0;vertical-align:middle;"><div style="border-left:5px solid #2e7d32;background:#edf7ee;padding:8px 12px;border-radius:4px;">✅ <b>Verificación.</b> Al reabrir aparecen las cuatro funciones con los precios de la tabla y Verano Eterno muestra Sí en Reembolsada. Editar y eliminar todavía responden «Operación no implementada».</div></td>
<td style="width:52%;border:none;padding:0;vertical-align:middle;"><img src="img/pel_fase2.png" width="100%" /></td>
</tr></table>

</div>

<div style="page-break-before: always;"></div>

<a id="fase-3"></a>

## Fase 3 · Actualización y eliminación

<div style="background:#1f3a5f;color:#ffffff;padding:12px 16px;border-radius:6px;margin:8px 0 14px 0;font-size:13.5px;">
<b>Parte de:</b> ej05-PEL_Paso03 &nbsp;·&nbsp; <b>Archivo:</b> FuncionDAOMySQL &nbsp;·&nbsp; <b>Resultado:</b> CRUD completo y verificación del enunciado cumplida
</div>

<a id="p-3-1"></a>

### 3.1 actualizar

1. Declarar `SQL_UPDATE`: las mismas 9 columnas del **mapa de parámetros** y el `id` en el `?` 10.

```java
private static final String SQL_UPDATE =
        "UPDATE funcion SET id_tipo = ?, pelicula = ?, duracion_min = ?, "
        + "entradas = ?, sala = ?, es_3d = ?, distribuidora = ?, "
        + "dias_en_cartelera = ?, reembolsada = ? WHERE id = ?";
```

2. Implementar `actualizar` con el patrón DAO, reutilizando `asignarParametros`.

```java
@Override
public void actualizar(Funcion funcion) throws PersistenciaException {
    int filas;
    try (Connection conexion = ConexionBD.getConnection();
         PreparedStatement ps = conexion.prepareStatement(SQL_UPDATE)) {
        asignarParametros(ps, funcion);
        ps.setInt(10, funcion.getId());
        filas = ps.executeUpdate();
    } catch (SQLException e) {
        throw new PersistenciaException("No se pudo actualizar la función "
                + funcion.getPelicula() + ".", e);
    }
    if (filas == 0) {
        throw new PersistenciaException(
                "No se pudo actualizar: no existe la función con id "
                + funcion.getId() + ".");
    }
}
```

<div style="border-left:5px solid #2e7d32;background:#edf7ee;padding:8px 14px;margin:10px 0;border-radius:4px;">

✅ **Verificación.** Editar La Última Estación, cambiar los días en cartelera a 35 y marcar Entradas reembolsadas: su precio pasa a $3.600 y Reembolsada muestra Sí.

</div>

<div style="page-break-before: always;"></div>

<a id="p-3-2"></a>

### 3.2 eliminar

1. Declarar `SQL_DELETE`.
2. Implementar `eliminar` con el patrón DAO y el `id` en el `?` 1.

```java
private static final String SQL_DELETE = "DELETE FROM funcion WHERE id = ?";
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
                "No se pudo eliminar la función con id " + id + ".", e);
    }
    if (filas == 0) {
        throw new PersistenciaException(
                "No se pudo eliminar: no existe la función con id " + id + ".");
    }
}
```

<div style="border-left:5px solid #b26a00;background:#fff6e5;padding:8px 14px;margin:10px 0;border-radius:4px;">

⚠️ **Atención.** `executeUpdate` devuelve cuántas filas cambiaron. Si es 0, el `id` no existe: se informa con `PersistenciaException`.

</div>

<div style="page-break-before: always;"></div>

<div style="break-inside: avoid;">

<a id="p-3-3"></a>

### 3.3 Verificación final

<div style="border-left:5px solid #2e7d32;background:#edf7ee;padding:8px 14px;margin:10px 0;border-radius:4px;">

✅ **Lista de verificación del enunciado**

- [ ] Las cuatro funciones de prueba quedan registradas con sus precios.
- [ ] La Última Estación con 35 días y reembolsada: $3.600, Reembolsada Sí.
- [ ] Al cerrar y reabrir aparecen las mismas funciones, con La Última Estación cambiada y Verano Eterno con Reembolsada Sí.
- [ ] Se elimina Ciudad de Cristal y al reabrir ya no aparece.
- [ ] Sin MySQL encendido, el área de mensajes informa el problema y la aplicación no se cierra ni muestra errores en la consola.
- [ ] `SELECT * FROM funcion;` muestra exactamente lo mismo que la ventana, incluido `reembolsada`.

</div>

<table style="width:100%;border:none;">
<tr>
<td style="width:50%;text-align:center;border:none;"><img src="img/pel_fase3.png" width="100%" /><br/><span style="font-size:12px;color:#5a6b7d;">La Última Estación editada y Ciudad de Cristal eliminada</span></td>
<td style="width:50%;text-align:center;border:none;"><img src="img/pel_fase4.png" width="100%" /><br/><span style="font-size:12px;color:#5a6b7d;">Sin conexión con MySQL</span></td>
</tr>
</table>

</div>

<div style="page-break-before: always;"></div>

<a id="anexo-b"></a>

## Anexo · Mapa rápido de errores

| Síntoma | Causa probable | Qué hacer |
|---|---|---|
| `Communications link failure` | MySQL apagado o puerto distinto | Encender MySQL; revisar el puerto de la URL. |
| `Access denied for user` | Usuario o clave incorrectos | Corregir `USUARIO` y `CLAVE` en `ConexionBD`. |
| `Unknown database 'peliculas'` | Script no ejecutado | Ejecutar `scripts/peliculas_mysql.sql`. |
| `No suitable driver found` | Falta el conector | Revisar la dependencia y recargar Maven (1.1). |
| `Check constraint ... is violated` | Parámetros en otro orden | Revisar el mapa de parámetros y `asignarParametros` (2.2). |
| El reembolso vuelve a «No» al reabrir | Falta `marcarReembolsada()` al leer | Revisar `crearFuncion` (2.1). |
| Editar o eliminar no hace nada | Falta `setId` al leer | Asignar el `id` en `crearFuncion` (2.1). |
| La ventana sigue diciendo «no implementada» | Método aún en esqueleto | Implementar la operación de la fase que corresponde. |
