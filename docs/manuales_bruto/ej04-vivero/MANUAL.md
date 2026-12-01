<div style="text-align:center;padding-top:40px;">

<div style="font-size:13px;letter-spacing:3px;color:#5a6b7d;">DSY1102 · PROGRAMACIÓN ORIENTADA A OBJETOS · EA3</div>

<div style="font-size:34px;font-weight:bold;color:#1f3a5f;margin-top:18px;">Manual de solución</div>

<div style="font-size:24px;color:#1f3a5f;margin-top:6px;">ej04 · Vivero Hojas del Sur</div>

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
| `ej04-vivero_base` | Fase 0: el proyecto del docente, sin cambios. |
| `ej04-VIV_Paso02` | Fase 1 resuelta. Se desarrolla la fase 2. |
| `ej04-VIV_Paso03` | Fases 1 y 2 resueltas. Se desarrolla la fase 3. |
| `ej04-vivero_solucion` | Las 3 fases resueltas, con tres versiones de comentarios. |
| `ej04-vivero_practice` | Copia de la base para subir el avance propio. |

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
| 1 | `pom.xml` → `ConexionBD` → `PlantaDAOMySQL` (nuevo) → `MainController` | «Conexión OK» y la ventana informa «Operación no implementada». |
| 2 | `PlantaDAOMySQL` | Se registran plantas y se ven al reabrir. |
| 3 | `PlantaDAOMySQL` | Editar y eliminar funcionan; se cumple toda la verificación del enunciado. |

<div style="page-break-before: always;"></div>

<a id="fase-0"></a>

## Fase 0 · Punto de partida

<div style="background:#1f3a5f;color:#ffffff;padding:12px 16px;border-radius:6px;margin:8px 0 14px 0;font-size:13.5px;">
<b>Rama:</b> ej04-vivero_base &nbsp;·&nbsp; <b>Archivos:</b> ninguno &nbsp;·&nbsp; <b>Resultado:</b> base de datos creada y ventana abierta sin DAO
</div>

<a id="p-0-1"></a>

### 0.1 Crear la base de datos

1. En MySQL (Workbench o consola), ejecutar `scripts/vivero_mysql.sql` completo.

<div style="border-left:5px solid #1565c0;background:#e8f1fb;padding:8px 14px;margin:10px 0;border-radius:4px;">

👁️ **Revisar** las tablas del script: `tipo_planta` (1 = Interior, 2 = Exterior) y `planta`, que guarda ambos tipos; cada fila usa solo las columnas de su tipo y deja las otras en `NULL`.

</div>

| Columna de `planta` | Interior | Exterior |
|---|:---:|:---:|
| `id` (AUTO_INCREMENT) | MySQL | MySQL |
| `id_tipo` (FK a `tipo_planta`) | **1** | **2** |
| `nombre`, `altura_cm`, `cantidad` | ✔ | ✔ |
| `volumen_maceta_litros` | ✔ | NULL |
| `especie`, `resistente_heladas`, `lista_para_despacho` | NULL | ✔ |

<a id="p-0-2"></a>

### 0.2 Reconocer el proyecto

| Archivo | Qué se hace |
|---|---|
| `pom.xml` | Conector JDBC (fase 1). |
| `conexion/ConexionBD.java` | Datos de conexión (fase 1). |
| `dao/PlantaDAOMySQL.java` | **Crear** (fases 1, 2 y 3). |
| `controller/MainController.java` | Cambiar una línea (fase 1). |
| Modelo, `PlantaDAO`, `PersistenciaException`, `Launcher`, `App`, vista y scripts | 🔒 **No modificar.** |

<div style="break-inside: avoid;">

<a id="p-0-3"></a>

### 0.3 Ejecutar la base

1. Ejecutar `Launcher` (o `mvn javafx:run`).

<table style="width:100%;border:none;margin:8px 0;"><tr>
<td style="width:68%;border:none;padding:0 10px 0 0;vertical-align:middle;"><div style="border-left:5px solid #2e7d32;background:#edf7ee;padding:8px 12px;border-radius:4px;">✅ <b>Verificación.</b> La ventana abre con la tabla vacía y el área de mensajes dice «Aún no hay una implementación de PlantaDAO asignada en MainController».</div></td>
<td style="width:32%;border:none;padding:0;vertical-align:middle;"><img src="img/viv_fase0.png" width="100%" /></td>
</tr></table>

</div>

<div style="page-break-before: always;"></div>

<a id="fase-1"></a>

## Fase 1 · Configuración, conexión e integración

<div style="background:#1f3a5f;color:#ffffff;padding:12px 16px;border-radius:6px;margin:8px 0 14px 0;font-size:13.5px;">
<b>Parte de:</b> fase 0 &nbsp;·&nbsp; <b>Archivos:</b> pom.xml → ConexionBD → PlantaDAOMySQL → MainController &nbsp;·&nbsp; <b>Resultado:</b> conexión probada y DAO conectado a la ventana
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
private static final String URL = "jdbc:mysql://localhost:3306/vivero";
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

✅ **Verificación.** La consola muestra `Conexión OK: jdbc:mysql://localhost:3306/vivero`. Si muestra un error, ver el [Anexo](#anexo-b).

</div>

<a id="p-1-3"></a>

### 1.3 Esqueleto del DAO

1. Crear `dao/PlantaDAOMySQL.java`, que implementa `PlantaDAO`.
2. Implementar los cuatro métodos lanzando `PersistenciaException`.

```java
public class PlantaDAOMySQL implements PlantaDAO {
    @Override
    public List<Planta> obtenerTodos() throws PersistenciaException {
        throw new PersistenciaException("Operación no implementada");
    }
    @Override
    public void insertar(Planta planta) throws PersistenciaException {
        throw new PersistenciaException("Operación no implementada");
    }
    @Override
    public void actualizar(Planta planta) throws PersistenciaException {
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
2. Importar `cl.duoc.vivero.dao.PlantaDAOMySQL`.

```java
private final PlantaDAO dao = new PlantaDAOMySQL();
```

<div style="border-left:5px solid #616161;background:#f2f2f2;padding:8px 14px;margin:10px 0;border-radius:4px;">

🔒 **No modificar** nada más del controlador. El controlador no lleva SQL ni datos de conexión.

</div>

<div style="break-inside: avoid;">

<a id="p-1-5"></a>

### 1.5 Verificación de la fase

1. Ejecutar `Launcher`.

<table style="width:100%;border:none;margin:8px 0;"><tr>
<td style="width:48%;border:none;padding:0 10px 0 0;vertical-align:middle;"><div style="border-left:5px solid #2e7d32;background:#edf7ee;padding:8px 12px;border-radius:4px;">✅ <b>Verificación.</b> La ventana abre y el área de mensajes dice «Error al leer la información: Operación no implementada». Esto confirma que la ventana ya usa <code>PlantaDAOMySQL</code>.</div></td>
<td style="width:52%;border:none;padding:0;vertical-align:middle;"><img src="img/viv_fase1.png" width="100%" /></td>
</tr></table>

</div>

<div style="page-break-before: always;"></div>

<a id="fase-2"></a>

## Fase 2 · Lectura e inserción

<div style="background:#1f3a5f;color:#ffffff;padding:12px 16px;border-radius:6px;margin:8px 0 14px 0;font-size:13.5px;">
<b>Parte de:</b> ej04-VIV_Paso02 &nbsp;·&nbsp; <b>Archivo:</b> PlantaDAOMySQL &nbsp;·&nbsp; <b>Resultado:</b> la tabla muestra lo almacenado y se registran plantas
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

| ? | Columna | Interior | Exterior |
|:---:|---|---|---|
| 1 | `id_tipo` | `TIPO_INTERIOR` (1) | `TIPO_EXTERIOR` (2) |
| 2 | `nombre` | `getNombre()` | `getNombre()` |
| 3 | `altura_cm` | `getAlturaCm()` | `getAlturaCm()` |
| 4 | `cantidad` | `getCantidad()` | `getCantidad()` |
| 5 | `volumen_maceta_litros` | `getVolumenMacetaLitros()` | `setNull` |
| 6 | `especie` | `setNull` | `getEspecie()` |
| 7 | `resistente_heladas` | `setNull` | `isResistenteHeladas()` |
| 8 | `lista_para_despacho` | `setNull` | `estaListaParaDespacho()` |

<div style="page-break-before: always;"></div>

<a id="p-2-1"></a>

### 2.1 obtenerTodos

1. Declarar las constantes de tipo y `SQL_SELECT`.

```java
private static final int TIPO_INTERIOR = 1;
private static final int TIPO_EXTERIOR = 2;

private static final String SQL_SELECT =
        "SELECT id, id_tipo, nombre, altura_cm, cantidad, volumen_maceta_litros, "
        + "especie, resistente_heladas, "
        + "lista_para_despacho FROM planta ORDER BY id";
```

2. Implementar `obtenerTodos` con el patrón DAO, recorriendo el `ResultSet`.

```java
@Override
public List<Planta> obtenerTodos() throws PersistenciaException {
    List<Planta> plantas = new ArrayList<>();
    try (Connection conexion = ConexionBD.getConnection();
         PreparedStatement ps = conexion.prepareStatement(SQL_SELECT);
         ResultSet rs = ps.executeQuery()) {
        while (rs.next()) {
            plantas.add(crearPlanta(rs));
        }
    } catch (SQLException e) {
        throw new PersistenciaException(
                "No se pudieron obtener las plantas de la base de datos.", e);
    }
    return plantas;
}
```

3. Crear el método de apoyo `crearPlanta`: `id_tipo` decide la subclase.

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

<div style="border-left:5px solid #b26a00;background:#fff6e5;padding:8px 14px;margin:10px 0;border-radius:4px;">

⚠️ **Atención.** Los constructores no reciben el `id` ni el dato de despacho. El `id` se asigna después con `setId` (sin él, editar y eliminar no encuentran la fila). El despacho se registra con `marcarListaParaDespacho()` solo si la fila lo tiene en `true`: toda `PlantaExterior` nueva parte sin estar lista para despacho.

</div>

<div style="border-left:5px solid #2e7d32;background:#edf7ee;padding:8px 14px;margin:10px 0;border-radius:4px;">

✅ **Verificación.** La ventana abre con la tabla vacía y **sin** mensaje de error. Registrar todavía responde «Operación no implementada».

</div>

<a id="p-2-2"></a>

### 2.2 insertar

1. Declarar `SQL_INSERT`. El `id` no se envía: lo genera MySQL.

```java
private static final String SQL_INSERT =
        "INSERT INTO planta (id_tipo, nombre, altura_cm, cantidad, "
        + "volumen_maceta_litros, especie, resistente_heladas, "
        + "lista_para_despacho) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
```

2. Crear el método de apoyo `asignarParametros`, siguiendo el **mapa de parámetros**.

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

3. Implementar `insertar` con el patrón DAO.

```java
@Override
public void insertar(Planta planta) throws PersistenciaException {
    try (Connection conexion = ConexionBD.getConnection();
         PreparedStatement ps = conexion.prepareStatement(SQL_INSERT)) {
        asignarParametros(ps, planta);
        ps.executeUpdate();
    } catch (SQLException e) {
        throw new PersistenciaException(
                "No se pudo insertar la planta " + planta.getNombre() + ".", e);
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

| Tipo | Nombre | Altura | Cantidad | Datos específicos | Precio |
|---|---|:---:|:---:|---|---|
| Interior | Menta | 20 cm | 15 | Maceta 0,8 L | $8.000 |
| Interior | Helecho | 40 cm | 12 | Maceta 6,5 L | $10.000 |
| Exterior | Menta | 35 cm | 20 | Mentha spicata · Heladas sí · Despacho sí | $6.600 |
| Exterior | Rosal | 90 cm | 8 | Rosa x hybrida · Heladas no · Despacho no | $5.500 |

2. Cerrar y volver a abrir la aplicación.

<table style="width:100%;border:none;margin:8px 0;"><tr>
<td style="width:48%;border:none;padding:0 10px 0 0;vertical-align:middle;"><div style="border-left:5px solid #2e7d32;background:#edf7ee;padding:8px 12px;border-radius:4px;">✅ <b>Verificación.</b> Al reabrir aparecen las cuatro plantas con los precios de la tabla y Menta de exterior muestra Sí en Despacho. Editar y eliminar todavía responden «Operación no implementada».</div></td>
<td style="width:52%;border:none;padding:0;vertical-align:middle;"><img src="img/viv_fase2.png" width="100%" /></td>
</tr></table>

</div>

<div style="page-break-before: always;"></div>

<a id="fase-3"></a>

## Fase 3 · Actualización y eliminación

<div style="background:#1f3a5f;color:#ffffff;padding:12px 16px;border-radius:6px;margin:8px 0 14px 0;font-size:13.5px;">
<b>Parte de:</b> ej04-VIV_Paso03 &nbsp;·&nbsp; <b>Archivo:</b> PlantaDAOMySQL &nbsp;·&nbsp; <b>Resultado:</b> CRUD completo y verificación del enunciado cumplida
</div>

<a id="p-3-1"></a>

### 3.1 actualizar

1. Declarar `SQL_UPDATE`: las mismas 8 columnas del **mapa de parámetros** y el `id` en el `?` 9.

```java
private static final String SQL_UPDATE =
        "UPDATE planta SET id_tipo = ?, nombre = ?, altura_cm = ?, cantidad = ?, "
        + "volumen_maceta_litros = ?, especie = ?, resistente_heladas = ?, "
        + "lista_para_despacho = ? WHERE id = ?";
```

2. Implementar `actualizar` con el patrón DAO, reutilizando `asignarParametros`.

```java
@Override
public void actualizar(Planta planta) throws PersistenciaException {
    int filas;
    try (Connection conexion = ConexionBD.getConnection();
         PreparedStatement ps = conexion.prepareStatement(SQL_UPDATE)) {
        asignarParametros(ps, planta);
        ps.setInt(9, planta.getId());
        filas = ps.executeUpdate();
    } catch (SQLException e) {
        throw new PersistenciaException(
                "No se pudo actualizar la planta " + planta.getNombre() + ".", e);
    }
    if (filas == 0) {
        throw new PersistenciaException(
                "No se pudo actualizar: no existe la planta con id "
                + planta.getId() + ".");
    }
}
```

<div style="border-left:5px solid #2e7d32;background:#edf7ee;padding:8px 14px;margin:10px 0;border-radius:4px;">

✅ **Verificación.** Editar Menta de interior y cambiar la maceta a 6,0 L: su precio pasa a $10.000.

</div>

<div style="page-break-before: always;"></div>

<a id="p-3-2"></a>

### 3.2 eliminar

1. Declarar `SQL_DELETE`.
2. Implementar `eliminar` con el patrón DAO y el `id` en el `?` 1.

```java
private static final String SQL_DELETE = "DELETE FROM planta WHERE id = ?";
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
                "No se pudo eliminar la planta con id " + id + ".", e);
    }
    if (filas == 0) {
        throw new PersistenciaException(
                "No se pudo eliminar: no existe la planta con id " + id + ".");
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

- [ ] Las cuatro plantas de prueba quedan registradas con sus precios.
- [ ] Menta de interior con maceta de 6,0 L: $10.000.
- [ ] Al cerrar y reabrir aparecen las mismas plantas, con Menta de interior cambiada y Menta de exterior con despacho Sí.
- [ ] Se elimina Helecho y al reabrir ya no aparece.
- [ ] Sin MySQL encendido, el área de mensajes informa el problema y la aplicación no se cierra ni muestra errores en la consola.
- [ ] `SELECT * FROM planta;` muestra exactamente lo mismo que la ventana, incluido `lista_para_despacho`.

</div>

<table style="width:100%;border:none;">
<tr>
<td style="width:50%;text-align:center;border:none;"><img src="img/viv_fase3.png" width="100%" /><br/><span style="font-size:12px;color:#5a6b7d;">Menta de interior editada y Helecho eliminado</span></td>
<td style="width:50%;text-align:center;border:none;"><img src="img/viv_fase4.png" width="100%" /><br/><span style="font-size:12px;color:#5a6b7d;">Sin conexión con MySQL</span></td>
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
| `Unknown database 'vivero'` | Script no ejecutado | Ejecutar `scripts/vivero_mysql.sql`. |
| `No suitable driver found` | Falta el conector | Revisar la dependencia y recargar Maven (1.1). |
| `Check constraint ... is violated` | Parámetros en otro orden | Revisar el mapa de parámetros y `asignarParametros` (2.2). |
| El despacho vuelve a «No» al reabrir | Falta `marcarListaParaDespacho()` al leer | Revisar `crearPlanta` (2.1). |
| Editar o eliminar no hace nada | Falta `setId` al leer | Asignar el `id` en `crearPlanta` (2.1). |
| La ventana sigue diciendo «no implementada» | Método aún en esqueleto | Implementar la operación de la fase que corresponde. |
