<div style="text-align:center;padding-top:40px;">

<div style="font-size:13px;letter-spacing:3px;color:#5a6b7d;">DSY1102 · PROGRAMACIÓN ORIENTADA A OBJETOS · EA3</div>

<div style="font-size:34px;font-weight:bold;color:#1f3a5f;margin-top:18px;">Manual de solución</div>

<div style="font-size:24px;color:#1f3a5f;margin-top:6px;">ej01 · Ruta Austral Excursiones</div>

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
| `ej01-excursiones_base` | Fase 0: el proyecto del docente, sin cambios. |
| `EXC_Paso02_practice` | Fase 1 resuelta. Se desarrolla la fase 2. |
| `EXC_Paso03_practice` | Fases 1 y 2 resueltas. Se desarrolla la fase 3. |
| `ej01-excursiones_solucion` | Las 3 fases resueltas, con tres versiones de comentarios. |
| `ej01-excursiones_practice` | Copia de la base para subir el avance propio. |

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
&nbsp;&nbsp;&nbsp;&nbsp;[3.1 actualizar](#p-3-1) · [3.2 eliminar](#p-3-2) · [3.3 README.md](#p-3-3) · [3.4 Verificación final](#p-3-4)

**[Anexo A · Trabajo en pareja con Git](#anexo-a)**

**[Anexo B · Mapa rápido de errores](#anexo-b)**

</div>

<div style="margin-top:28px;"></div>

| Fase | Archivos, en orden | Resultado al terminar |
|---|---|---|
| 0 | (ninguno) | La ventana abre y avisa que falta el DAO. |
| 1 | `pom.xml` → `ConexionBD` → `ExcursionDAOMySQL` (nuevo) → `MainController` | «Conexión OK» y la ventana informa «Operación no implementada». |
| 2 | `ExcursionDAOMySQL` | Se registran excursiones y se ven al reabrir. |
| 3 | `ExcursionDAOMySQL` → `README.md` | Editar y eliminar funcionan; se cumple toda la verificación del enunciado. |

<div style="page-break-before: always;"></div>

<a id="fase-0"></a>

## Fase 0 · Punto de partida

<div style="background:#1f3a5f;color:#ffffff;padding:12px 16px;border-radius:6px;margin:8px 0 14px 0;font-size:13.5px;">
<b>Rama:</b> ej01-excursiones_base &nbsp;·&nbsp; <b>Archivos:</b> ninguno &nbsp;·&nbsp; <b>Resultado:</b> base de datos creada y ventana abierta sin DAO
</div>

<a id="p-0-1"></a>

### 0.1 Crear la base de datos

1. Abrir MySQL (Workbench o consola).
2. Ejecutar `scripts/excursiones_mysql.sql` completo.

<div style="border-left:5px solid #1565c0;background:#e8f1fb;padding:8px 14px;margin:10px 0;border-radius:4px;">

👁️ **Revisar** las dos tablas que crea el script. `tipo_excursion` tiene 1 = Trekking y 2 = Kayak. `excursion` guarda ambos tipos: cada fila usa solo las columnas de su tipo y deja las otras en `NULL`.

</div>

| Columna de `excursion` | Trekking | Kayak |
|---|:---:|:---:|
| `id` (AUTO_INCREMENT) | la genera MySQL | la genera MySQL |
| `id_tipo` (FK a `tipo_excursion`) | **1** | **2** |
| `codigo`, `participantes`, `distancia_km` | ✔ | ✔ |
| `desnivel_metros`, `guia_bilingue`, `seguro_incluido` | ✔ | NULL |
| `duracion_horas` | NULL | ✔ |

<a id="p-0-2"></a>

### 0.2 Reconocer el proyecto

| Archivo | Qué se hace |
|---|---|
| `pom.xml` | Agregar el conector JDBC (fase 1). |
| `conexion/ConexionBD.java` | Completar los datos de conexión (fase 1). |
| `dao/ExcursionDAOMySQL.java` | **Crear** (fases 1, 2 y 3). |
| `controller/MainController.java` | Cambiar una línea (fase 1). |
| `README.md` | **Crear** (fase 3). |
| Modelo, `ExcursionDAO`, `PersistenciaException`, `Launcher`, `App`, vista y scripts | 🔒 **No modificar.** |

<div style="break-inside: avoid;">

<a id="p-0-3"></a>

### 0.3 Ejecutar la base

1. Ejecutar `Launcher` (o `mvn javafx:run`).

<table style="width:100%;border:none;margin:8px 0;"><tr>
<td style="width:55%;border:none;padding:0 10px 0 0;vertical-align:middle;"><div style="border-left:5px solid #2e7d32;background:#edf7ee;padding:8px 12px;border-radius:4px;">✅ <b>Verificación.</b> La ventana abre con la tabla vacía y el área de mensajes dice «Aún no hay una implementación de ExcursionDAO asignada en MainController».</div></td>
<td style="width:45%;border:none;padding:0;vertical-align:middle;"><img src="img/exc_fase0.png" width="100%" /></td>
</tr></table>

</div>

<div style="page-break-before: always;"></div>

<a id="fase-1"></a>

## Fase 1 · Configuración, conexión e integración

<div style="background:#1f3a5f;color:#ffffff;padding:12px 16px;border-radius:6px;margin:8px 0 14px 0;font-size:13.5px;">
<b>Parte de:</b> fase 0 &nbsp;·&nbsp; <b>Archivos:</b> pom.xml → ConexionBD → ExcursionDAOMySQL → MainController &nbsp;·&nbsp; <b>Resultado:</b> conexión probada y DAO conectado a la ventana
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
private static final String URL = "jdbc:mysql://localhost:3306/excursiones";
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

✅ **Verificación.** La consola muestra `Conexión OK: jdbc:mysql://localhost:3306/excursiones`. Si muestra un error, ver el [Anexo B](#anexo-b).

</div>

<a id="p-1-3"></a>

### 1.3 Esqueleto del DAO

1. Crear `dao/ExcursionDAOMySQL.java`, que implementa `ExcursionDAO`.
2. Implementar los cuatro métodos lanzando `PersistenciaException`.

```java
public class ExcursionDAOMySQL implements ExcursionDAO {
    @Override
    public List<Excursion> obtenerTodos() throws PersistenciaException {
        throw new PersistenciaException("Operación no implementada");
    }
    @Override
    public void insertar(Excursion excursion) throws PersistenciaException {
        throw new PersistenciaException("Operación no implementada");
    }
    @Override
    public void actualizar(Excursion excursion) throws PersistenciaException {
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
2. Importar `cl.duoc.excursiones.dao.ExcursionDAOMySQL`.

```java
private final ExcursionDAO dao = new ExcursionDAOMySQL();
```

<div style="border-left:5px solid #616161;background:#f2f2f2;padding:8px 14px;margin:10px 0;border-radius:4px;">

🔒 **No modificar** nada más del controlador. El controlador no lleva SQL ni datos de conexión.

</div>

<div style="break-inside: avoid;">

<a id="p-1-5"></a>

### 1.5 Verificación de la fase

1. Ejecutar `Launcher`.

<table style="width:100%;border:none;margin:8px 0;"><tr>
<td style="width:48%;border:none;padding:0 10px 0 0;vertical-align:middle;"><div style="border-left:5px solid #2e7d32;background:#edf7ee;padding:8px 12px;border-radius:4px;">✅ <b>Verificación.</b> La ventana abre y el área de mensajes dice «Error al leer la información: Operación no implementada». Esto confirma que la ventana ya usa <code>ExcursionDAOMySQL</code>.</div></td>
<td style="width:52%;border:none;padding:0;vertical-align:middle;"><img src="img/exc_fase1.png" width="100%" /></td>
</tr></table>

</div>

<div style="page-break-before: always;"></div>

<a id="fase-2"></a>

## Fase 2 · Lectura e inserción

<div style="background:#1f3a5f;color:#ffffff;padding:12px 16px;border-radius:6px;margin:8px 0 14px 0;font-size:13.5px;">
<b>Parte de:</b> EXC_Paso02_practice &nbsp;·&nbsp; <b>Archivo:</b> ExcursionDAOMySQL &nbsp;·&nbsp; <b>Resultado:</b> la tabla muestra lo almacenado y se registran excursiones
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

**Mapa de parámetros.** `SQL_INSERT` y `SQL_UPDATE` usan las mismas 8 columnas en el mismo orden:

| ? | Columna | Trekking | Kayak |
|:---:|---|---|---|
| 1 | `id_tipo` | `TIPO_TREKKING` (1) | `TIPO_KAYAK` (2) |
| 2 | `codigo` | `getCodigo()` | `getCodigo()` |
| 3 | `participantes` | `getParticipantes()` | `getParticipantes()` |
| 4 | `distancia_km` | `getDistanciaKm()` | `getDistanciaKm()` |
| 5 | `desnivel_metros` | `getDesnivelMetros()` | `setNull` |
| 6 | `guia_bilingue` | `isGuiaBilingue()` | `setNull` |
| 7 | `seguro_incluido` | `isSeguroIncluido()` | `setNull` |
| 8 | `duracion_horas` | `setNull` | `getDuracionHoras()` |

<div style="page-break-before: always;"></div>

<a id="p-2-1"></a>

### 2.1 obtenerTodos

1. Declarar las constantes de tipo y `SQL_SELECT`.

```java
private static final int TIPO_TREKKING = 1;
private static final int TIPO_KAYAK = 2;

private static final String SQL_SELECT =
        "SELECT id, id_tipo, codigo, participantes, distancia_km, desnivel_metros, "
        + "guia_bilingue, seguro_incluido, duracion_horas FROM excursion ORDER BY id";
```

2. Implementar `obtenerTodos` con el patrón DAO, recorriendo el `ResultSet`.

```java
@Override
public List<Excursion> obtenerTodos() throws PersistenciaException {
    List<Excursion> excursiones = new ArrayList<>();
    try (Connection conexion = ConexionBD.getConnection();
         PreparedStatement ps = conexion.prepareStatement(SQL_SELECT);
         ResultSet rs = ps.executeQuery()) {
        while (rs.next()) {
            excursiones.add(crearExcursion(rs));
        }
    } catch (SQLException e) {
        throw new PersistenciaException("No se pudieron obtener las excursiones de la base de datos.", e);
    }
    return excursiones;
}
```

3. Crear el método de apoyo `crearExcursion`: `id_tipo` decide la subclase.

```java
private Excursion crearExcursion(ResultSet rs) throws SQLException {
    Excursion excursion;
    if (rs.getInt("id_tipo") == TIPO_TREKKING) {
        excursion = new Trekking(
                rs.getString("codigo"),
                rs.getInt("participantes"),
                rs.getDouble("distancia_km"),
                rs.getDouble("desnivel_metros"),
                rs.getBoolean("guia_bilingue"),
                rs.getBoolean("seguro_incluido"));
    } else {
        excursion = new Kayak(
                rs.getString("codigo"),
                rs.getInt("participantes"),
                rs.getDouble("distancia_km"),
                rs.getDouble("duracion_horas"));
    }
    excursion.setId(rs.getInt("id"));
    return excursion;
}
```

<div style="border-left:5px solid #b26a00;background:#fff6e5;padding:8px 14px;margin:10px 0;border-radius:4px;">

⚠️ **Atención.** Los constructores no reciben el `id`: se asigna después con `setId`. Sin él, editar y eliminar no encuentran la fila.

</div>

<div style="border-left:5px solid #2e7d32;background:#edf7ee;padding:8px 14px;margin:10px 0;border-radius:4px;">

✅ **Verificación.** La ventana abre con la tabla vacía y **sin** mensaje de error. Registrar todavía responde «Operación no implementada».

</div>

<a id="p-2-2"></a>

### 2.2 insertar

1. Declarar `SQL_INSERT`. El `id` no se envía: lo genera MySQL.

```java
private static final String SQL_INSERT =
        "INSERT INTO excursion (id_tipo, codigo, participantes, distancia_km, desnivel_metros, "
        + "guia_bilingue, seguro_incluido, duracion_horas) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
```

2. Crear el método de apoyo `asignarParametros`, siguiendo el **mapa de parámetros**.

```java
private void asignarParametros(PreparedStatement ps, Excursion excursion) throws SQLException {
    ps.setString(2, excursion.getCodigo());
    ps.setInt(3, excursion.getParticipantes());
    ps.setDouble(4, excursion.getDistanciaKm());
    if (excursion instanceof Trekking trekking) {
        ps.setInt(1, TIPO_TREKKING);
        ps.setDouble(5, trekking.getDesnivelMetros());
        ps.setBoolean(6, trekking.isGuiaBilingue());
        ps.setBoolean(7, trekking.isSeguroIncluido());
        ps.setNull(8, Types.DECIMAL);
    } else if (excursion instanceof Kayak kayak) {
        ps.setInt(1, TIPO_KAYAK);
        ps.setNull(5, Types.DECIMAL);
        ps.setNull(6, Types.BOOLEAN);
        ps.setNull(7, Types.BOOLEAN);
        ps.setDouble(8, kayak.getDuracionHoras());
    }
}
```

3. Implementar `insertar` con el patrón DAO.

```java
@Override
public void insertar(Excursion excursion) throws PersistenciaException {
    try (Connection conexion = ConexionBD.getConnection();
         PreparedStatement ps = conexion.prepareStatement(SQL_INSERT)) {
        asignarParametros(ps, excursion);
        ps.executeUpdate();
    } catch (SQLException e) {
        throw new PersistenciaException("No se pudo insertar la excursión " + excursion.getCodigo() + ".", e);
    }
}
```

<div style="border-left:5px solid #b26a00;background:#fff6e5;padding:8px 14px;margin:10px 0;border-radius:4px;">

⚠️ **Atención.** Las columnas del otro tipo se envían con `setNull`, no con 0 ni `false`: el esquema espera `NULL` y `CHECK (... > 0)` rechaza los ceros.

</div>

<div style="break-inside: avoid;">

<a id="p-2-3"></a>

### 2.3 Verificación de la fase

1. Registrar desde la ventana los datos de prueba.

| Tipo | Código | Part. | Dist. (km) | Datos específicos | Por persona / total |
|---|---|:---:|:---:|---|---|
| Trekking | TRK-01 | 8 | 12.5 | Desnivel 950 · Guía sí · Seguro sí | $58.500 / $468.000 |
| Trekking | TRK-02 | 12 | 7.0 | Desnivel 420 · Guía no · Seguro no | $45.000 / $540.000 |
| Kayak | KAY-01 | 6 | 9.0 | Duración 4.5 h | $69.000 / $414.000 |
| Kayak | KAY-02 | 10 | 5.0 | Duración 2.0 h | $60.000 / $600.000 |

2. Cerrar y volver a abrir la aplicación.

<table style="width:100%;border:none;margin:8px 0;"><tr>
<td style="width:48%;border:none;padding:0 10px 0 0;vertical-align:middle;"><div style="border-left:5px solid #2e7d32;background:#edf7ee;padding:8px 12px;border-radius:4px;">✅ <b>Verificación.</b> Al reabrir aparecen las cuatro excursiones con los valores de la tabla. Editar y eliminar todavía responden «Operación no implementada».</div></td>
<td style="width:52%;border:none;padding:0;vertical-align:middle;"><img src="img/exc_fase2.png" width="100%" /></td>
</tr></table>

</div>

<div style="page-break-before: always;"></div>

<a id="fase-3"></a>

## Fase 3 · Actualización y eliminación

<div style="background:#1f3a5f;color:#ffffff;padding:12px 16px;border-radius:6px;margin:8px 0 14px 0;font-size:13.5px;">
<b>Parte de:</b> EXC_Paso03_practice &nbsp;·&nbsp; <b>Archivos:</b> ExcursionDAOMySQL → README.md &nbsp;·&nbsp; <b>Resultado:</b> CRUD completo y verificación del enunciado cumplida
</div>

<a id="p-3-1"></a>

### 3.1 actualizar

1. Declarar `SQL_UPDATE`: las mismas 8 columnas del **mapa de parámetros** y el `id` en el `?` 9.

```java
private static final String SQL_UPDATE =
        "UPDATE excursion SET id_tipo = ?, codigo = ?, participantes = ?, distancia_km = ?, "
        + "desnivel_metros = ?, guia_bilingue = ?, seguro_incluido = ?, duracion_horas = ? "
        + "WHERE id = ?";
```

2. Implementar `actualizar` con el patrón DAO, reutilizando `asignarParametros`.

```java
@Override
public void actualizar(Excursion excursion) throws PersistenciaException {
    int filas;
    try (Connection conexion = ConexionBD.getConnection();
         PreparedStatement ps = conexion.prepareStatement(SQL_UPDATE)) {
        asignarParametros(ps, excursion);
        ps.setInt(9, excursion.getId());
        filas = ps.executeUpdate();
    } catch (SQLException e) {
        throw new PersistenciaException("No se pudo actualizar la excursión " + excursion.getCodigo() + ".", e);
    }
    if (filas == 0) {
        throw new PersistenciaException("No se pudo actualizar: no existe la excursión con id " + excursion.getId() + ".");
    }
}
```

<div style="border-left:5px solid #2e7d32;background:#edf7ee;padding:8px 14px;margin:10px 0;border-radius:4px;">

✅ **Verificación.** Editar TRK-01 y desmarcar Guía bilingüe: pasa a $45.000 por persona y $360.000 en total.

</div>

<div style="page-break-before: always;"></div>

<a id="p-3-2"></a>

### 3.2 eliminar

1. Declarar `SQL_DELETE`.
2. Implementar `eliminar` con el patrón DAO y el `id` en el `?` 1.

```java
private static final String SQL_DELETE = "DELETE FROM excursion WHERE id = ?";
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
        throw new PersistenciaException("No se pudo eliminar la excursión con id " + id + ".", e);
    }
    if (filas == 0) {
        throw new PersistenciaException("No se pudo eliminar: no existe la excursión con id " + id + ".");
    }
}
```

<div style="border-left:5px solid #b26a00;background:#fff6e5;padding:8px 14px;margin:10px 0;border-radius:4px;">

⚠️ **Atención.** `executeUpdate` devuelve cuántas filas cambiaron. Si es 0, el `id` no existe: se informa con `PersistenciaException`.

</div>

<a id="p-3-3"></a>

### 3.3 README.md

1. Crear `README.md` en la raíz del proyecto con estas secciones:

| Sección | Contenido |
|---|---|
| Integrantes | Nombre completo de ambos y las ramas que desarrolló cada uno. |
| Motor de base de datos | MySQL 8 y el conector `mysql-connector-j`. |
| Crear la base de datos | Ejecutar `scripts/excursiones_mysql.sql` y revisar `ConexionBD`. |
| Ejecutar la aplicación | Clase `Launcher` o `mvn javafx:run`. |

<div style="break-inside: avoid;">

<a id="p-3-4"></a>

### 3.4 Verificación final

<div style="border-left:5px solid #2e7d32;background:#edf7ee;padding:8px 14px;margin:10px 0;border-radius:4px;">

✅ **Lista de verificación del enunciado**

- [ ] Las cuatro excursiones de prueba quedan registradas con sus valores.
- [ ] TRK-01 sin guía bilingüe: $45.000 / $360.000.
- [ ] Al cerrar y reabrir aparecen las mismas excursiones, con TRK-01 cambiada.
- [ ] Se elimina KAY-02 y al reabrir ya no aparece.
- [ ] Sin MySQL encendido, el área de mensajes informa el problema y la aplicación no se cierra ni muestra errores en la consola.
- [ ] `SELECT * FROM excursion;` muestra exactamente lo mismo que la ventana.

</div>

<table style="width:100%;border:none;">
<tr>
<td style="width:50%;text-align:center;border:none;"><img src="img/exc_fase3.png" width="100%" /><br/><span style="font-size:12px;color:#5a6b7d;">TRK-01 editada y KAY-02 eliminada</span></td>
<td style="width:50%;text-align:center;border:none;"><img src="img/exc_fase4.png" width="100%" /><br/><span style="font-size:12px;color:#5a6b7d;">Sin conexión con MySQL</span></td>
</tr>
</table>

</div>

<div style="page-break-before: always;"></div>

<a id="anexo-a"></a>

## Anexo A · Trabajo en pareja con Git

<div style="background:#1f3a5f;color:#ffffff;padding:12px 16px;border-radius:6px;margin:8px 0 14px 0;font-size:13.5px;">
<b>Se evalúa:</b> el repositorio en la etiqueta v1.0 &nbsp;·&nbsp; <b>Regla:</b> nadie hace commits directos en main
</div>

1. Cada integrante configura su identidad (nombre completo y correo institucional).

```bash
git config --global user.name "Nombre Apellido"
git config --global user.email "correo@duocuc.cl"
```

2. **Integrante 1:** crea el repositorio privado `excursiones-ea3-apellido1-apellido2`, invita a la pareja y al docente, y sube el proyecto base con su `.gitignore` en `main`. Mensaje: `Proyecto base EA3`.

```text
target/
.idea/
*.iml
.vscode/
```

3. **Integrante 2:** acepta la invitación y clona el repositorio.
4. Desarrollar cada rama según el reparto, en este orden:

| Orden | Rama | Integrante | Fases de este manual |
|:---:|---|:---:|---|
| 1 | `feature/conexion` | 2 | 1.1, 1.2 y 1.3 |
| 2 | `feature/lectura-insercion` | 1 | 2.1 y 2.2 |
| 2 | `feature/actualizacion-eliminacion` | 2 | 3.1 y 3.2 |
| 3 | `feature/integracion` | 1 | 1.4, verificación de la sección 3 del enunciado y 3.3 |

<div style="border-left:5px solid #b26a00;background:#fff6e5;padding:8px 14px;margin:10px 0;border-radius:4px;">

⚠️ **Atención.** En pareja, el paso 1.4 (asignar el DAO en `MainController`) va en `feature/integracion`, al final, no en `feature/conexion`. Las dos ramas del orden 2 se crean desde `main` **después** de fusionar `feature/conexion` y se trabajan en paralelo.

</div>

5. Integrar cada rama con un pull request (título y descripción). Lo revisa el otro integrante, que deja un comentario o una aprobación antes de fusionar.
6. Si hay conflicto, lo resuelve quien abrió el pull request, conservando el trabajo de ambos.
7. Con todo fusionado y funcionando desde `main`, crear y subir la etiqueta.

```bash
git checkout main
git pull
git tag v1.0
git push origin v1.0
```

<div style="border-left:5px solid #c62828;background:#fdecea;padding:8px 14px;margin:10px 0;border-radius:4px;">

❌ **Prohibido.** Mensajes de commit genéricos (`cambios`, `avance`, `final`), subir contraseñas personales y hacer commits después del cierre de la sesión. Cada integrante debe tener al menos tres commits propios.

</div>

<a id="anexo-b"></a>

## Anexo B · Mapa rápido de errores

| Síntoma | Causa probable | Qué hacer |
|---|---|---|
| `Communications link failure` | MySQL apagado o puerto distinto | Encender MySQL; revisar el puerto de la URL. |
| `Access denied for user` | Usuario o clave incorrectos | Corregir `USUARIO` y `CLAVE` en `ConexionBD`. |
| `Unknown database 'excursiones'` | Script no ejecutado | Ejecutar `scripts/excursiones_mysql.sql`. |
| `No suitable driver found` | Falta el conector | Revisar la dependencia y recargar Maven (1.1). |
| `Check constraint ... is violated` | Se envió 0 en vez de `NULL` | Usar `setNull` para las columnas del otro tipo (2.2). |
| Editar o eliminar no hace nada | Falta `setId` al leer | Asignar el `id` en `crearExcursion` (2.1). |
| La ventana sigue diciendo «no implementada» | Método aún en esqueleto | Implementar la operación de la fase que corresponde. |
