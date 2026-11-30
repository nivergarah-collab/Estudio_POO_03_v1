<div style="text-align:center;padding-top:40px;">

<div style="font-size:13px;letter-spacing:3px;color:#5a6b7d;">DSY1102 · PROGRAMACIÓN ORIENTADA A OBJETOS · EA3</div>

<div style="font-size:34px;font-weight:bold;color:#1f3a5f;margin-top:18px;">Manual de solución</div>

<div style="font-size:24px;color:#1f3a5f;margin-top:6px;">ej03 · Empresa de Capacitación</div>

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
| `ej03-capacitacion_base` | Fase 0: el proyecto del docente, sin cambios. |
| `CAP_Paso02_practice` | Fase 1 resuelta. Se desarrolla la fase 2. |
| `CAP_Paso03_practice` | Fases 1 y 2 resueltas. Se desarrolla la fase 3. |
| `ej03-capacitacion_solucion` | Las 3 fases resueltas, con tres versiones de comentarios. |
| `ej03-capacitacion_practice` | Copia de la base para subir el avance propio. |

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
| 1 | `pom.xml` → `ConexionBD` → `CursoDAOMySQL` (nuevo) → `MainController` | «Conexión OK» y la ventana informa «Operación no implementada». |
| 2 | `CursoDAOMySQL` | Se registran cursos y se ven al reabrir. |
| 3 | `CursoDAOMySQL` | Editar y eliminar funcionan; se cumple toda la verificación del enunciado. |

<div style="page-break-before: always;"></div>

<a id="fase-0"></a>

## Fase 0 · Punto de partida

<div style="background:#1f3a5f;color:#ffffff;padding:12px 16px;border-radius:6px;margin:8px 0 14px 0;font-size:13.5px;">
<b>Rama:</b> ej03-capacitacion_base &nbsp;·&nbsp; <b>Archivos:</b> ninguno &nbsp;·&nbsp; <b>Resultado:</b> base de datos creada y ventana abierta sin DAO
</div>

<a id="p-0-1"></a>

### 0.1 Crear la base de datos

1. En MySQL (Workbench o consola), ejecutar `scripts/capacitacion_mysql.sql` completo.

<div style="border-left:5px solid #1565c0;background:#e8f1fb;padding:8px 14px;margin:10px 0;border-radius:4px;">

👁️ **Revisar** las tablas del script: `tipo_curso` (1 = Certificado, 2 = Libre) y `curso`, que guarda ambos tipos; cada fila usa solo las columnas de su tipo y deja las otras en `NULL`.

</div>

| Columna de `curso` | Certificado | Libre |
|---|:---:|:---:|
| `id` (AUTO_INCREMENT) | MySQL | MySQL |
| `id_tipo` (FK a `tipo_curso`) | **1** | **2** |
| `codigo`, `duracion_horas`, `cupo_maximo` | ✔ | ✔ |
| `entidad_certificadora`, `evaluacion_al_dia`,<br/>`diploma_emitido` | ✔ | NULL |
| `inscritos` | NULL | ✔ |

<a id="p-0-2"></a>

### 0.2 Reconocer el proyecto

| Archivo | Qué se hace |
|---|---|
| `pom.xml` | Conector JDBC (fase 1). |
| `conexion/ConexionBD.java` | Datos de conexión (fase 1). |
| `dao/CursoDAOMySQL.java` | **Crear** (fases 1, 2 y 3). |
| `controller/MainController.java` | Cambiar una línea (fase 1). |
| Modelo, `CursoDAO`, `PersistenciaException`, `Launcher`, `App`, vista y scripts | 🔒 **No modificar.** |

<div style="break-inside: avoid;">

<a id="p-0-3"></a>

### 0.3 Ejecutar la base

1. Ejecutar `Launcher` (o `mvn javafx:run`).

<table style="width:100%;border:none;margin:8px 0;"><tr>
<td style="width:68%;border:none;padding:0 10px 0 0;vertical-align:middle;"><div style="border-left:5px solid #2e7d32;background:#edf7ee;padding:8px 12px;border-radius:4px;">✅ <b>Verificación.</b> La ventana abre con la tabla vacía y el área de mensajes dice «Aún no hay una implementación de CursoDAO asignada en MainController».</div></td>
<td style="width:32%;border:none;padding:0;vertical-align:middle;"><img src="img/cap_fase0.png" width="100%" /></td>
</tr></table>

</div>

<div style="page-break-before: always;"></div>

<a id="fase-1"></a>

## Fase 1 · Configuración, conexión e integración

<div style="background:#1f3a5f;color:#ffffff;padding:12px 16px;border-radius:6px;margin:8px 0 14px 0;font-size:13.5px;">
<b>Parte de:</b> fase 0 &nbsp;·&nbsp; <b>Archivos:</b> pom.xml → ConexionBD → CursoDAOMySQL → MainController &nbsp;·&nbsp; <b>Resultado:</b> conexión probada y DAO conectado a la ventana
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
private static final String URL = "jdbc:mysql://localhost:3306/capacitacion";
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

✅ **Verificación.** La consola muestra `Conexión OK: jdbc:mysql://localhost:3306/capacitacion`. Si muestra un error, ver el [Anexo](#anexo-b).

</div>

<a id="p-1-3"></a>

### 1.3 Esqueleto del DAO

1. Crear `dao/CursoDAOMySQL.java`, que implementa `CursoDAO`.
2. Implementar los cuatro métodos lanzando `PersistenciaException`.

```java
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

<div style="border-left:5px solid #2e7d32;background:#edf7ee;padding:8px 14px;margin:10px 0;border-radius:4px;">

✅ **Verificación.** El proyecto compila.

</div>

<a id="p-1-4"></a>

### 1.4 Asignar el DAO en MainController

1. En la línea marcada `EA3`, reemplazar `null` por la implementación.
2. Importar `cl.duoc.capacitacion.dao.CursoDAOMySQL`.

```java
private final CursoDAO dao = new CursoDAOMySQL();
```

<div style="border-left:5px solid #616161;background:#f2f2f2;padding:8px 14px;margin:10px 0;border-radius:4px;">

🔒 **No modificar** nada más del controlador. El controlador no lleva SQL ni datos de conexión.

</div>

<div style="break-inside: avoid;">

<a id="p-1-5"></a>

### 1.5 Verificación de la fase

1. Ejecutar `Launcher`.

<table style="width:100%;border:none;margin:8px 0;"><tr>
<td style="width:48%;border:none;padding:0 10px 0 0;vertical-align:middle;"><div style="border-left:5px solid #2e7d32;background:#edf7ee;padding:8px 12px;border-radius:4px;">✅ <b>Verificación.</b> La ventana abre y el área de mensajes dice «Error al leer la información: Operación no implementada». Esto confirma que la ventana ya usa <code>CursoDAOMySQL</code>.</div></td>
<td style="width:52%;border:none;padding:0;vertical-align:middle;"><img src="img/cap_fase1.png" width="100%" /></td>
</tr></table>

</div>

<div style="page-break-before: always;"></div>

<a id="fase-2"></a>

## Fase 2 · Lectura e inserción

<div style="background:#1f3a5f;color:#ffffff;padding:12px 16px;border-radius:6px;margin:8px 0 14px 0;font-size:13.5px;">
<b>Parte de:</b> CAP_Paso02_practice &nbsp;·&nbsp; <b>Archivo:</b> CursoDAOMySQL &nbsp;·&nbsp; <b>Resultado:</b> la tabla muestra lo almacenado y se registran cursos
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

| ? | Columna | Certificado | Libre |
|:---:|---|---|---|
| 1 | `id_tipo` | `TIPO_CERTIFICADO` (1) | `TIPO_LIBRE` (2) |
| 2 | `codigo` | `getCodigo()` | `getCodigo()` |
| 3 | `duracion_horas` | `getDuracionHoras()` | `getDuracionHoras()` |
| 4 | `cupo_maximo` | `getCupoMaximo()` | `getCupoMaximo()` |
| 5 | `entidad_certificadora` | `getEntidadCertificadora()` | `setNull` |
| 6 | `evaluacion_al_dia` | `isEvaluacionAlDia()` | `setNull` |
| 7 | `diploma_emitido` | `tieneDiplomaEmitido()` | `setNull` |
| 8 | `inscritos` | `setNull` | `getInscritos()` |

<div style="page-break-before: always;"></div>

<a id="p-2-1"></a>

### 2.1 obtenerTodos

1. Declarar las constantes de tipo y `SQL_SELECT`.

```java
private static final int TIPO_CERTIFICADO = 1;
private static final int TIPO_LIBRE = 2;

private static final String SQL_SELECT =
        "SELECT id, id_tipo, codigo, duracion_horas, cupo_maximo, entidad_certificadora, "
        + "evaluacion_al_dia, diploma_emitido, inscritos FROM curso ORDER BY id";
```

2. Implementar `obtenerTodos` con el patrón DAO, recorriendo el `ResultSet`.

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
        throw new PersistenciaException("No se pudieron obtener los cursos de la base de datos.", e);
    }
    return cursos;
}
```

3. Crear el método de apoyo `crearCurso`: `id_tipo` decide la subclase.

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

<div style="border-left:5px solid #b26a00;background:#fff6e5;padding:8px 14px;margin:10px 0;border-radius:4px;">

⚠️ **Atención.** Los constructores no reciben el `id` ni el diploma. El `id` se asigna después con `setId` (sin él, editar y eliminar no encuentran la fila). El diploma se registra con `emitirDiploma()` solo si la fila lo tiene en `true`: todo `CursoCertificado` nuevo parte sin diploma.

</div>

<div style="border-left:5px solid #2e7d32;background:#edf7ee;padding:8px 14px;margin:10px 0;border-radius:4px;">

✅ **Verificación.** La ventana abre con la tabla vacía y **sin** mensaje de error. Registrar todavía responde «Operación no implementada».

</div>

<a id="p-2-2"></a>

### 2.2 insertar

1. Declarar `SQL_INSERT`. El `id` no se envía: lo genera MySQL.

```java
private static final String SQL_INSERT =
        "INSERT INTO curso (id_tipo, codigo, duracion_horas, cupo_maximo, entidad_certificadora, "
        + "evaluacion_al_dia, diploma_emitido, inscritos) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
```

2. Crear el método de apoyo `asignarParametros`, siguiendo el **mapa de parámetros**.

```java
private void asignarParametros(PreparedStatement ps, Curso curso) throws SQLException {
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

3. Implementar `insertar` con el patrón DAO.

```java
@Override
public void insertar(Curso curso) throws PersistenciaException {
    try (Connection conexion = ConexionBD.getConnection();
         PreparedStatement ps = conexion.prepareStatement(SQL_INSERT)) {
        asignarParametros(ps, curso);
        ps.executeUpdate();
    } catch (SQLException e) {
        throw new PersistenciaException("No se pudo insertar el curso " + curso.getCodigo() + ".", e);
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

| Tipo | Código | Duración | Cupo | Datos específicos | Costo |
|---|---|:---:|:---:|---|---|
| Certificado | CERT-01 | 40 h | 25 | SENCE · Evaluación sí · Diploma sí | $85.000 |
| Certificado | CERT-02 | 60 h | 30 | ChileValora · Evaluación no · Diploma no | $102.000 |
| Libre | LIB-01 | 12 h | 40 | 35 inscritos | $49.500 |
| Libre | LIB-02 | 8 h | 20 | 15 inscritos | $45.000 |

2. Cerrar y volver a abrir la aplicación.

<table style="width:100%;border:none;margin:8px 0;"><tr>
<td style="width:48%;border:none;padding:0 10px 0 0;vertical-align:middle;"><div style="border-left:5px solid #2e7d32;background:#edf7ee;padding:8px 12px;border-radius:4px;">✅ <b>Verificación.</b> Al reabrir aparecen los cuatro cursos con los costos de la tabla y CERT-01 muestra Sí en Diploma. Editar y eliminar todavía responden «Operación no implementada».</div></td>
<td style="width:52%;border:none;padding:0;vertical-align:middle;"><img src="img/cap_fase2.png" width="100%" /></td>
</tr></table>

</div>

<div style="page-break-before: always;"></div>

<a id="fase-3"></a>

## Fase 3 · Actualización y eliminación

<div style="background:#1f3a5f;color:#ffffff;padding:12px 16px;border-radius:6px;margin:8px 0 14px 0;font-size:13.5px;">
<b>Parte de:</b> CAP_Paso03_practice &nbsp;·&nbsp; <b>Archivo:</b> CursoDAOMySQL &nbsp;·&nbsp; <b>Resultado:</b> CRUD completo y verificación del enunciado cumplida
</div>

<a id="p-3-1"></a>

### 3.1 actualizar

1. Declarar `SQL_UPDATE`: las mismas 8 columnas del **mapa de parámetros** y el `id` en el `?` 9.

```java
private static final String SQL_UPDATE =
        "UPDATE curso SET id_tipo = ?, codigo = ?, duracion_horas = ?, cupo_maximo = ?, "
        + "entidad_certificadora = ?, evaluacion_al_dia = ?, diploma_emitido = ?, inscritos = ? "
        + "WHERE id = ?";
```

2. Implementar `actualizar` con el patrón DAO, reutilizando `asignarParametros`.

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
        throw new PersistenciaException("No se pudo actualizar el curso " + curso.getCodigo() + ".", e);
    }
    if (filas == 0) {
        throw new PersistenciaException("No se pudo actualizar: no existe el curso con id " + curso.getId() + ".");
    }
}
```

<div style="border-left:5px solid #2e7d32;background:#edf7ee;padding:8px 14px;margin:10px 0;border-radius:4px;">

✅ **Verificación.** Editar CERT-02 y marcar Evaluación final al día: su costo pasa a $85.000 y su diploma sigue en No.

</div>

<div style="page-break-before: always;"></div>

<a id="p-3-2"></a>

### 3.2 eliminar

1. Declarar `SQL_DELETE`.
2. Implementar `eliminar` con el patrón DAO y el `id` en el `?` 1.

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
        throw new PersistenciaException("No se pudo eliminar el curso con id " + id + ".", e);
    }
    if (filas == 0) {
        throw new PersistenciaException("No se pudo eliminar: no existe el curso con id " + id + ".");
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

- [ ] Los cuatro cursos de prueba quedan registrados con sus costos.
- [ ] CERT-02 con la evaluación al día: $85.000, diploma No.
- [ ] Al cerrar y reabrir aparecen los mismos cursos, con CERT-02 cambiado y CERT-01 con diploma Sí.
- [ ] Se elimina LIB-02 y al reabrir ya no aparece.
- [ ] Sin MySQL encendido, el área de mensajes informa el problema y la aplicación no se cierra ni muestra errores en la consola.
- [ ] `SELECT * FROM curso;` muestra exactamente lo mismo que la ventana, incluido `diploma_emitido`.

</div>

<table style="width:100%;border:none;">
<tr>
<td style="width:50%;text-align:center;border:none;"><img src="img/cap_fase3.png" width="100%" /><br/><span style="font-size:12px;color:#5a6b7d;">CERT-02 editado y LIB-02 eliminado</span></td>
<td style="width:50%;text-align:center;border:none;"><img src="img/cap_fase4.png" width="100%" /><br/><span style="font-size:12px;color:#5a6b7d;">Sin conexión con MySQL</span></td>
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
| `Unknown database 'capacitacion'` | Script no ejecutado | Ejecutar `scripts/capacitacion_mysql.sql`. |
| `No suitable driver found` | Falta el conector | Revisar la dependencia y recargar Maven (1.1). |
| `Check constraint ... is violated` | Parámetros en otro orden | Revisar el mapa de parámetros y `asignarParametros` (2.2). |
| El diploma vuelve a «No» al reabrir | Falta `emitirDiploma()` al leer | Revisar `crearCurso` (2.1). |
| Editar o eliminar no hace nada | Falta `setId` al leer | Asignar el `id` en `crearCurso` (2.1). |
| La ventana sigue diciendo «no implementada» | Método aún en esqueleto | Implementar la operación de la fase que corresponde. |
