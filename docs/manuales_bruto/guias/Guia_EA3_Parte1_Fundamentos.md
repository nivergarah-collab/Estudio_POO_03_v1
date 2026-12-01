<div class="portada">

<div style="font-size:13px;letter-spacing:3px;color:#5a6b7d;">DSY1102 · PROGRAMACIÓN ORIENTADA A OBJETOS · EA3</div>

<div style="font-size:36px;font-weight:bold;color:#1f3a5f;margin-top:22px;">Guía tutorial EA3</div>

<div style="font-size:22px;color:#1f3a5f;margin-top:10px;">JavaFX + MySQL con el patrón DAO</div>

<div style="font-size:16px;color:#5a6b7d;margin-top:18px;">Caso base: ej03 · Empresa de Capacitación</div>

<div style="font-size:13px;color:#5a6b7d;margin-top:60px;">Material de estudio personal, creado con apoyo de IA. No es material oficial.</div>

</div>

# <a id="m0"></a>Cómo usar esta guía

Esta guía está pensada para **leer sin computador**. Todo lo que necesitas ver está escrito aquí: el código, las tablas y los resultados esperados.

## Qué se da por sabido

Ya conoces de la EP2 y de tu curso de Oracle:

- Clases, herencia, clases abstractas, interfaces, polimorfismo.
- Validaciones con `IllegalArgumentException`.
- JavaFX básico: FXML, controlador, `@FXML`, `TableView`.
- Tablas, PK, FK, `NULL`, `CHECK`, y las sentencias `SELECT`, `INSERT`, `UPDATE`, `DELETE`.

Por eso esta guía **no** repasa esos temas. Se concentra en lo nuevo de la EA3 y en lo difícil:

- Cómo Java habla con MySQL (**JDBC**).
- Cómo se ordena ese código (**patrón DAO**).
- Los **conceptos de Java** que el profe usa en sus soluciones y que son distintos a los que usaste en la EP2.
- El caso **Capacitación resuelto línea por línea**.
- Cómo **adaptar** la solución al caso que te toque en la prueba.

## Los recuadros

> 💡 **Idea clave.** El concepto central de la sección. Si recuerdas solo una cosa, que sea esta.

> 🔍 **Ejemplo / línea por línea.** Código explicado pieza por pieza.

> ⚠️ **Atención.** Error frecuente o detalle fácil de olvidar.

> ❌ **Prohibido.** Lo que el enunciado no permite. Hacerlo cuesta puntos.

> ✅ **Verificación.** Cómo saber que algo quedó bien.

> 🧠 **Para memorizar.** Fórmulas y plantillas para aprender de memoria.

> ❓ **Pregúntate.** Una pregunta corta para comprobar que entendiste. La respuesta está justo debajo.

## Orden recomendado

1. Módulos 1 a 3: qué pide la prueba y cómo está armado el proyecto.
2. Módulo 4: los conceptos de Java que más cuestan.
3. Módulos 5 a 8: MySQL, Maven, JDBC y DAO.
4. Módulo 9: Capacitación resuelto fase por fase. **Es el corazón de la guía.**
5. Módulos 10 y 11: cómo usa el controlador tu DAO, y los errores típicos.
6. Módulo 12: cómo adaptar todo a otro caso.
7. Módulos 13 a 15: ejercicios en papel, soluciones y la plantilla para memorizar.

> 💡 Si tienes poco tiempo, lee el **Módulo 9** y la **plantilla del Módulo 15**. Con eso ya puedes resolver la prueba.

# <a id="indice"></a>Índice

<div class="toc">

**[Cómo usar esta guía](#m0)**

**[Módulo 1 · La prueba en una página](#m1)**

**[Módulo 2 · De la EP2 a la EA3: qué cambia](#m2)**

**[Módulo 3 · El mapa del proyecto](#m3)**

**[Módulo 4 · Conceptos de Java que usa el profe](#m4)**
&nbsp;&nbsp;&nbsp;&nbsp;[4.1 Programar contra la interfaz](#m4-1) · [4.2 Excepciones checked](#m4-2) · [4.3 try-with-resources](#m4-3)
&nbsp;&nbsp;&nbsp;&nbsp;[4.4 instanceof con variable](#m4-4) · [4.5 Constantes y SQL en varias líneas](#m4-5)
&nbsp;&nbsp;&nbsp;&nbsp;[4.6 Clase utilitaria](#m4-6) · [4.7 Leer lambdas](#m4-7) · [4.8 id y dato marcado](#m4-8)

**[Módulo 5 · Lo justo de MySQL](#m5)**

**[Módulo 6 · Maven y el conector](#m6)**

**[Módulo 7 · JDBC desde cero](#m7)**
&nbsp;&nbsp;&nbsp;&nbsp;[7.1 Connection](#m7-1) · [7.2 PreparedStatement](#m7-2) · [7.3 Ejecutar](#m7-3) · [7.4 ResultSet](#m7-4)
&nbsp;&nbsp;&nbsp;&nbsp;[7.5 NULL y setNull](#m7-5) · [7.6 SQLException](#m7-6) · [7.7 Por qué no concatenar](#m7-7)

**[Módulo 8 · El patrón DAO](#m8)**

**[Módulo 9 · Capacitación fase por fase](#m9)**
&nbsp;&nbsp;&nbsp;&nbsp;[Fase 0](#m9-0) · [Fase 1](#m9-1) · [Fase 2](#m9-2) · [Fase 3](#m9-3) · [El DAO completo](#m9-4)

**[Módulo 10 · Cómo usa el controlador tu DAO](#m10)**

**[Módulo 11 · Errores típicos y cómo leerlos](#m11)**

**[Módulo 12 · Adaptar la solución a cualquier caso](#m12)**

**[Módulo 13 · Ejercicios en papel](#m13)**

**[Módulo 14 · Soluciones](#m14)**

**[Módulo 15 · Plantilla para memorizar y checklist](#m15)**

</div>

# <a id="m1"></a>Módulo 1 · La prueba en una página

## Qué te entregan

Un proyecto Maven con la aplicación **ya construida**, pero sin una clase que guarde los datos:

| Pieza | Estado | ¿La tocas? |
|---|---|---|
| Modelo (`Curso`, `CursoCertificado`, `CursoLibre`, `ConDiploma`) | Completo | 🔒 No |
| `CursoDAO` (interfaz) | Completa | 🔒 No |
| `PersistenciaException` | Completa | 🔒 No |
| `App`, `Launcher`, `main-view.fxml` | Completos | 🔒 No |
| `MainController` | Completo, con `dao = null` | Solo **una línea** |
| `ConexionBD` | URL, usuario y clave vacíos | Sí: completas 3 datos |
| `pom.xml` | Sin el conector de MySQL | Sí: agregas 1 dependencia |
| `scripts/capacitacion_mysql.sql` | Completo | 🔒 No: solo lo ejecutas |
| Tu clase DAO (`CursoDAOMySQL`) | **No existe** | Sí: **la creas tú** |

> 💡 **Idea clave.** Casi todo el puntaje está en **una sola clase nueva**: la que implementa `CursoDAO` contra MySQL. Lo demás son tres cambios pequeños.

## Lo que tienes que hacer (en este orden)

1. **Preparación.** Ejecutar el script en MySQL y agregar el conector al `pom.xml`.
2. **Conexión.** Completar `ConexionBD` y comprobar que conecta.
3. **DAO.** Crear `CursoDAOMySQL` con las cuatro operaciones: obtener todos, insertar, actualizar y eliminar.
4. **Integración.** En `MainController`, cambiar `null` por `new CursoDAOMySQL()`.
5. **Verificación.** Registrar los datos de prueba, editar, eliminar, cerrar y volver a abrir, y probar sin MySQL.

## Las reglas que más pesan

> ❌ **Prohibido.**
> - Armar SQL uniendo textos con los valores (`"... WHERE id = " + id`). Todo valor va con `?`.
> - Poner la URL, el usuario o la clave en otra clase que no sea `ConexionBD`.
> - Poner SQL en el controlador o en la vista.
> - Modificar el modelo, `CursoDAO`, `PersistenciaException`, `App`, `Launcher` o el FXML.

> ⚠️ **Atención.** Además, en **todas** las operaciones:
> - La conexión y los demás recursos se cierran siempre, incluso si hay error. En la práctica: `try (...)`.
> - Si la base de datos falla, se lanza `PersistenciaException` con un mensaje que diga **qué operación** falló.
> - Nada de `printStackTrace()` ni de mensajes en la consola: el error tiene que llegar a la ventana.

## Comportamiento esperado de la aplicación

- Al iniciar, la tabla muestra lo guardado. Si no hay nada, aparece vacía y **sin error**.
- Registrar, editar o eliminar cambia la base de datos, y la tabla lo muestra de inmediato.
- Sin conexión, el área de mensajes avisa el problema y la aplicación **no se cae**.
- Lo que muestra la ventana es **exactamente** lo que hay en la tabla de MySQL.

## Cómo repartir los 80 minutos

| Minutos | Qué haces |
|---|---|
| 0 – 10 | Leer el enunciado, ejecutar el script, revisar columnas, agregar el conector. |
| 10 – 20 | `ConexionBD` + prueba de conexión + esqueleto del DAO + línea del controlador. |
| 20 – 50 | `obtenerTodos` + `crearCurso` + `insertar` + `asignarParametros`. Probar. |
| 50 – 65 | `actualizar` + `eliminar`. Probar. |
| 65 – 75 | Verificación completa del enunciado (reabrir, sin MySQL, `SELECT *`). |
| 75 – 80 | Comprimir el proyecto y subirlo a AVA. |

> ⚠️ **Atención.** Un proyecto que **no compila** no permite evidenciar ningún indicador. Compila después de cada paso. Si algo no funciona a los 70 minutos, deja el esqueleto que compila en vez de código roto.

# <a id="m2"></a>Módulo 2 · De la EP2 a la EA3: qué cambia

En la EP2 guardaste los cursos en **archivos JSON** con Gson. En la EA3 los guardas en **MySQL**. La idea de fondo es la misma (separar *dónde se guarda* de *cómo se usa*), pero cambian varias piezas.

## Comparación lado a lado

| Tema | Tu EP2 | EA3 |
|---|---|---|
| Dónde se guarda | Dos archivos: `cursos_certificados.json` y `cursos_libres.json` | **Una tabla**: `curso`, con una columna `id_tipo` |
| Clase de acceso | `GsonCursoDao<T>`, genérica, una por tipo | **Una** clase: `CursoDAOMySQL` para ambos tipos |
| Intermediario | `CursoRepository` con listas en memoria | **No hay** listas: MySQL es la única fuente de verdad |
| Identificar un curso | No había id: se buscaba en la lista | `id` numérico que **genera MySQL** (`AUTO_INCREMENT`) |
| Operaciones | `leer()` y `guardar(lista)`: se reescribía todo | `obtenerTodos`, `insertar`, `actualizar`, `eliminar`: **una fila por vez** |
| Excepción propia | `PersistenciaException extends RuntimeException` | `PersistenciaException extends Exception` (**checked**) |
| Excepción que envuelves | `IOException` | `SQLException` |
| Recursos que cierras | `Reader` / `Writer` | `Connection`, `PreparedStatement`, `ResultSet` |
| Dependencia Maven | `gson` | `mysql-connector-j` |

## Los tres cambios de mentalidad

### 1. Ya no hay listas en memoria

En la EP2 tenías listas y las guardabas enteras en un archivo. En la EA3 **cada operación va directo a la base de datos**: insertar agrega una fila, eliminar borra una fila. Después de cada operación, el controlador vuelve a pedir **todo** con `obtenerTodos()` y redibuja la tabla.

> 💡 **Idea clave.** Tu DAO **no guarda nada en atributos**. No tiene listas ni estado. Cada método abre la conexión, hace su trabajo y la cierra.

### 2. Ahora cada curso tiene `id`

Como ya no hay listas, la única forma de decir *«edita este curso»* o *«borra este curso»* es con un identificador. Ese `id` lo inventa MySQL al insertar. Tu DAO lo lee y se lo pone al objeto con `setId(...)`.

### 3. La excepción ahora es *checked*

Esto cambia cómo escribes los métodos: ahora **tienes que** declarar `throws PersistenciaException` y el compilador te obliga a manejarla. Lo vemos con calma en el [Módulo 4.2](#m4-2).

> ❓ **Pregúntate.** ¿Por qué el DAO de la EA3 no necesita un `Repository` con listas?
>
> Porque la base de datos ya guarda y entrega los datos. Una lista sería una copia que podría quedar desactualizada respecto de MySQL.

# <a id="m3"></a>Módulo 3 · El mapa del proyecto

## Paquetes y responsabilidades

```text
cl.duoc.capacitacion
├── App, Launcher          → arrancan JavaFX               🔒
├── model                  → Curso, CursoCertificado,
│                            CursoLibre, ConDiploma        🔒
├── view (resources)       → main-view.fxml                🔒
├── controller             → MainController       (1 línea)
├── conexion               → ConexionBD           (3 datos)
└── dao                    → CursoDAO,
                             PersistenciaException         🔒
                             CursoDAOMySQL        ← LA CREAS
```

## Quién conoce a quién

| Clase | Conoce | **No** conoce |
|---|---|---|
| `MainController` | La interfaz `CursoDAO`, el modelo, la vista | SQL, MySQL, `ConexionBD` |
| `CursoDAOMySQL` | `ConexionBD`, el SQL, el modelo | La ventana, los botones |
| `ConexionBD` | URL, usuario y clave | Cursos, SQL |
| Modelo | Sus datos y reglas | Que existe una base de datos |

> 💡 **Idea clave.** Cada capa sabe **solo lo suyo**. Por eso puedes cambiar MySQL por Oracle (u otra cosa) creando otra clase DAO, sin tocar el controlador ni el modelo.

## Recorrido de un clic: «Registrar»

1. El usuario llena el formulario y presiona **Registrar**.
2. `MainController.onRegistrar()` construye un `CursoCertificado` o un `CursoLibre` con los datos del formulario. Si un dato es inválido, el modelo lanza `IllegalArgumentException` y se muestra el mensaje.
3. El controlador llama `dao.insertar(curso)`. Solo sabe que `dao` es un `CursoDAO`.
4. Java ejecuta **tu** `CursoDAOMySQL.insertar(curso)`.
5. Tu método pide una conexión a `ConexionBD.getConnection()`.
6. Prepara `INSERT ... VALUES (?, ?, ...)`, llena los `?` y ejecuta.
7. MySQL guarda la fila y le asigna un `id`.
8. Se cierran la conexión y el `PreparedStatement` (los cierra el `try`).
9. De vuelta en el controlador: `cargarTabla()` llama `dao.obtenerTodos()`, que lee todas las filas y las convierte en objetos.
10. La tabla se redibuja y aparece el mensaje verde «… registrado correctamente».

## Recorrido de un error: MySQL apagado

1. `ConexionBD.getConnection()` no logra conectar y lanza `SQLException`.
2. Tu `catch (SQLException e)` la atrapa y lanza `new PersistenciaException("No se pudo insertar el curso ...", e)`.
3. El controlador tiene `catch (PersistenciaException e)` y muestra `e.getMessage()` en rojo.
4. La aplicación sigue abierta. **No se cae.**

> 🧠 **Para memorizar.** `SQLException` nace en JDBC → **tu DAO la convierte** en `PersistenciaException` → **el controlador la muestra**. La `SQLException` nunca sale del DAO.

# <a id="m4"></a>Módulo 4 · Conceptos de Java que usa el profe

Este módulo junta lo que aparece en las soluciones del profe y que no usaste (o usaste distinto) en la EP2. Vale la pena leerlo con calma.

## <a id="m4-1"></a>4.1 Programar contra la interfaz

En el controlador está esta línea:

```java
private final CursoDAO dao = new CursoDAOMySQL();
```

Fíjate en los **dos tipos distintos**:

| Parte | Tipo | Qué significa |
|---|---|---|
| A la izquierda | `CursoDAO` (interfaz) | Lo que el controlador **puede pedir**: los 4 métodos. |
| A la derecha | `CursoDAOMySQL` (clase) | **Quién** hace el trabajo de verdad. |

Cuando el controlador llama `dao.insertar(curso)`, Java ejecuta el `insertar` de `CursoDAOMySQL`. Eso es **polimorfismo**: el mismo llamado funciona con cualquier clase que implemente `CursoDAO`.

> 💡 **Idea clave.** El controlador depende de la **interfaz**, no de MySQL. Si mañana hay una `CursoDAOOracle`, se cambia **solo el `new`** y nada más.

### ¿Por qué parte en `null`?

En la base que te entregan dice:

```java
// =====================================================================
// EA3: asigna aquí tu implementación de CursoDAO
//      (por ejemplo: = new MiImplementacionDAO();).
//      No es necesario modificar ninguna otra parte de esta clase.
// =====================================================================
private final CursoDAO dao = null;
```

Así el proyecto compila aunque tu clase todavía no exista. El controlador revisa ese caso con `hayDao()` y muestra «Aún no hay una implementación de CursoDAO asignada». Tu trabajo en la integración es **reemplazar `null`** e importar tu clase.

### ¿Por qué `final`?

`final` significa que el atributo se asigna **una vez** y no cambia. El controlador usa siempre el mismo DAO durante toda la ejecución.

## <a id="m4-2"></a>4.2 Excepciones *checked*: el cambio más importante

### Dos familias de excepciones

| | **Unchecked** | **Checked** |
|---|---|---|
| Hereda de | `RuntimeException` | `Exception` (pero no de `RuntimeException`) |
| Ejemplos | `IllegalArgumentException`, `NullPointerException` | `SQLException`, `IOException`, **`PersistenciaException` de la EA3** |
| ¿El compilador obliga a manejarla? | No | **Sí** |
| Tu EP2 | Tu `PersistenciaException` era de esta familia | — |

### Qué significa «el compilador obliga»

Si un método puede lanzar una excepción *checked*, tienes **dos opciones**, y si no eliges ninguna, **no compila**:

1. Atraparla con `try / catch`.
2. Declararla en la firma con `throws`, para que la maneje quien llama.

En la interfaz `CursoDAO` las cuatro operaciones dicen `throws PersistenciaException`. Por eso:

- Tu DAO **puede** lanzar `PersistenciaException` (está declarada).
- El controlador **está obligado** a atraparla. Ya lo hace, con `catch (PersistenciaException e)`.

### La regla de la firma

> ⚠️ **Atención.** Al implementar un método de una interfaz, **no puedes** lanzar una excepción *checked* que la interfaz no declare. Por eso tu DAO **no puede dejar escapar `SQLException`**: la interfaz no la declara. Si lo intentas, aparece el error de compilación *«overridden method does not throw SQLException»*.

Por eso todas las operaciones del DAO tienen esta forma:

```java
@Override
public void insertar(Curso curso) throws PersistenciaException {
    try (...) {
        ... // aquí JDBC puede lanzar SQLException
    } catch (SQLException e) {
        throw new PersistenciaException("No se pudo insertar ...", e);
    }
}
```

### Envolver la excepción (con su causa)

`PersistenciaException` tiene dos constructores:

```java
public PersistenciaException(String mensaje)                  // solo mensaje
public PersistenciaException(String mensaje, Throwable causa) // mensaje + causa
```

| Cuándo | Constructor | Ejemplo |
|---|---|---|
| Algo falló en JDBC (hay una `SQLException`) | **Con causa** | `new PersistenciaException("No se pudo insertar ...", e)` |
| Una regla tuya detecta el problema (no hubo `SQLException`) | Solo mensaje | `new PersistenciaException("No existe el curso con id 9")` |

Pasar `e` como causa **conserva el error original** dentro de la nueva excepción. Así nada se pierde, y el mensaje que ve el usuario es claro.

> 🧠 **Para memorizar.** `catch (SQLException e) { throw new PersistenciaException("No se pudo <operación> ...", e); }`
> El mensaje dice **qué operación** falló. La `e` va al final.

### Lo que no se hace

> ❌ **Prohibido.**
> - `catch (SQLException e) { e.printStackTrace(); }`: el error se pierde en la consola y la ventana no se entera.
> - `catch (SQLException e) { }` vacío: peor todavía, el error desaparece.
> - `catch (Exception e)`: atrapa demasiado (incluso tus propios errores de programación).

### Dos tipos de error, dos `catch`

El controlador maneja por separado:

- `IllegalArgumentException`: dato inválido del formulario (lo lanza el **modelo**).
- `PersistenciaException`: problema con la base de datos (lo lanza **tu DAO**).

Tú solo te preocupas de la segunda.

> ❓ **Pregúntate.** Si en `insertar` olvidas el `catch (SQLException e)`, ¿el problema aparece al ejecutar o al compilar?
>
> Al **compilar**. `SQLException` es checked y la firma de la interfaz no la permite.

## <a id="m4-3"></a>4.3 try-with-resources

Ya lo usaste en la EP2 con `Reader` y `Writer`. En la EA3 se vuelve **obligatorio** y con **varios recursos a la vez**.

### La forma

```java
try (Connection conexion = ConexionBD.getConnection();
     PreparedStatement ps = conexion.prepareStatement(SQL_SELECT);
     ResultSet rs = ps.executeQuery()) {
    // usar rs
} catch (SQLException e) {
    throw new PersistenciaException("...", e);
}
```

### Las reglas

1. Dentro de los paréntesis se declaran **recursos**: objetos que implementan `AutoCloseable`. `Connection`, `PreparedStatement` y `ResultSet` lo implementan.
2. Los recursos se separan con **punto y coma**. El último no lleva punto y coma.
3. Al salir del bloque, **por la razón que sea** (normal, `return` o excepción), Java llama `close()` de cada recurso.
4. Se cierran en **orden inverso**: primero `rs`, después `ps`, al final `conexion`.
5. Las variables declaradas ahí **solo existen dentro del bloque**.

> 💡 **Idea clave.** El enunciado pide que «la conexión y los demás recursos se cierren al terminar, incluso si ocurre un error». Un `try (...)` con los recursos adentro **cumple eso automáticamente**.

### Lo que te ahorra (versión antigua, solo para comparar)

```java
Connection conexion = null;
PreparedStatement ps = null;
try {
    conexion = ConexionBD.getConnection();
    ps = conexion.prepareStatement(SQL_INSERT);
    ...
} catch (SQLException e) {
    throw new PersistenciaException("...", e);
} finally {
    try { if (ps != null) ps.close(); } catch (SQLException ignorada) { }
    try { if (conexion != null) conexion.close(); }
    catch (SQLException ignorada) { }
}
```

Hace lo mismo, pero es largo y fácil de equivocar. **No lo uses en la prueba.**

### Detalle: el resultado que se usa después del `try`

En `actualizar` y `eliminar`, el número de filas se usa **después** del `try`. Como las variables de adentro mueren al cerrar el bloque, se declara **antes**:

```java
int filas;                       // declarada afuera
try (Connection conexion = ConexionBD.getConnection();
     PreparedStatement ps = conexion.prepareStatement(SQL_DELETE)) {
    ps.setInt(1, id);
    filas = ps.executeUpdate();  // asignada adentro
} catch (SQLException e) {
    throw new PersistenciaException("...", e);
}
if (filas == 0) { ... }          // usada afuera
```

> ❓ **Pregúntate.** ¿Por qué el compilador no reclama que `filas` podría no tener valor en el `if`?
>
> Porque si el `try` falla, el `catch` **lanza** una excepción y el método termina. La única forma de llegar al `if` es que `filas = ps.executeUpdate()` se haya ejecutado.

## <a id="m4-4"></a>4.4 `instanceof` con variable

Ya lo usaste en tu `CursoRepository` de la EP2. En el DAO es clave para saber qué subclase llegó:

```java
if (curso instanceof CursoCertificado certificado) {
    ps.setString(5, certificado.getEntidadCertificadora());
} else if (curso instanceof CursoLibre libre) {
    ps.setInt(8, libre.getInscritos());
}
```

`curso instanceof CursoCertificado certificado` hace **dos cosas a la vez**:

1. Pregunta si `curso` es un `CursoCertificado`.
2. Si lo es, crea la variable `certificado` **ya convertida**, lista para llamar `getEntidadCertificadora()`.

Es lo mismo que la forma antigua, pero sin el cast manual:

```java
if (curso instanceof CursoCertificado) {
    CursoCertificado certificado = (CursoCertificado) curso;
    ...
}
```

> 💡 **Idea clave.** `curso.getEntidadCertificadora()` **no compila**, porque `Curso` no tiene ese método. Por eso se necesita la variable de la subclase.

## <a id="m4-5"></a>4.5 Constantes `static final` y SQL en varias líneas

El profe deja el SQL y los números de tipo como **constantes** al comienzo de la clase:

```java
private static final int TIPO_CERTIFICADO = 1;
private static final int TIPO_LIBRE = 2;

private static final String SQL_DELETE = "DELETE FROM curso WHERE id = ?";
```

| Palabra | Significa |
|---|---|
| `private` | Solo se usa dentro del DAO. |
| `static` | Hay una sola copia para toda la clase, no una por objeto. |
| `final` | No cambia nunca. |
| `MAYUSCULAS_CON_GUION` | Convención de Java para las constantes. |

¿Por qué `TIPO_CERTIFICADO = 1`? Porque el script inserta `(1, 'Certificado')` y `(2, 'Libre')` en `tipo_curso`. Con la constante evitas un **«número mágico»** suelto en el código.

### SQL largo partido con `+`

```java
private static final String SQL_SELECT =
        "SELECT id, id_tipo, codigo, duracion_horas, cupo_maximo, "
        + "entidad_certificadora, evaluacion_al_dia, diploma_emitido, "
        + "inscritos FROM curso ORDER BY id";
```

Java une los pedazos y forma **un solo texto**.

> ⚠️ **Atención.** Cada pedazo debe **terminar con un espacio** antes de las comillas. Si escribes `"...inscritos" + "FROM curso"`, el resultado es `inscritosFROM curso`. MySQL a veces responde con un error de sintaxis y otras con un `Unknown column` que no tiene sentido (por ejemplo, `Unknown column 'id'`), porque lee `inscritosFROM` como una sola palabra. Esta es una de las fallas más comunes y cuesta encontrarla.

> 💡 **Idea clave.** Concatenar **pedazos fijos** de SQL con `+` está bien. Lo prohibido es concatenar **valores** (`"... WHERE id = " + id`). Los valores van **siempre** con `?`.

## <a id="m4-6"></a>4.6 Clase utilitaria: `ConexionBD`

```java
public class ConexionBD {
    private static final String URL = "jdbc:mysql://localhost:3306/capacitacion";
    private static final String USUARIO = "root";
    private static final String CLAVE = "root";

    private ConexionBD() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }
}
```

| Detalle | Para qué sirve |
|---|---|
| Constructor `private` | Nadie puede hacer `new ConexionBD()`. No tiene sentido crear objetos de esta clase. |
| Método `static` | Se llama con el nombre de la clase: `ConexionBD.getConnection()`. |
| `throws SQLException` | `getConnection` **no** atrapa el error: lo deja pasar al DAO, que sí lo convierte. |
| Constantes privadas | Los datos de conexión viven **solo aquí**. |

> 💡 **Idea clave.** Cada llamado a `getConnection()` entrega una conexión **nueva**. El DAO la usa en un `try (...)` y la cierra al terminar.

## <a id="m4-7"></a>4.7 Leer lambdas del controlador

No vas a escribir estas líneas, pero conviene entenderlas para no perderte al leer `MainController`:

```java
colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
```

Se lee así: «para cada fila `c` de la tabla, la columna Código muestra el `getCodigo()` del curso de esa fila (`c.getValue()`)».

```java
cbTipo.valueProperty().addListener((obs, anterior, actual) -> actualizarCamposPorTipo());
```

Se lee así: «cada vez que cambie el tipo elegido en el combo, llama `actualizarCamposPorTipo()`», que habilita o deshabilita los campos según el tipo.

```java
tabla.setItems(FXCollections.observableArrayList(dao.obtenerTodos()));
```

Se lee así: «toma la `List<Curso>` que entrega tu DAO, conviértela en una lista que la tabla pueda observar y muéstrala».

> 💡 **Idea clave.** La tabla muestra **lo que devuelve tu `obtenerTodos()`**. Si tu método devuelve objetos sin `id` o con datos incompletos, la tabla los mostrará mal.

## <a id="m4-8"></a>4.8 El `id` que vale 0 y el dato que se marca

### El `id`

`Curso` tiene `private int id;` y **no lo recibe en el constructor**. Mientras el curso no se ha guardado, `id` vale **0** (el valor por defecto de un `int`).

| Momento | Quién pone el `id` | Cómo |
|---|---|---|
| Al insertar | **MySQL** (`AUTO_INCREMENT`) | Tu `INSERT` **no** incluye la columna `id`. |
| Al leer | **Tu DAO** | `curso.setId(rs.getInt("id"))` después de crear el objeto. |
| Al editar | **El controlador** | `curso.setId(enEdicion.getId())` antes de llamar `dao.actualizar(curso)`. |

> ⚠️ **Atención.** Si al leer olvidas `setId`, todos los cursos quedan con id 0. La tabla se ve bien, pero **editar y eliminar no encuentran la fila** (`WHERE id = 0`).

### El dato que se «marca»: diploma emitido

`CursoCertificado` **no** recibe `diplomaEmitido` en su constructor: todo curso nuevo parte en `false`. Para dejarlo en `true` existe un método:

```java
certificado.emitirDiploma();   // diplomaEmitido = true
```

Por eso, al **leer** desde MySQL, tu DAO hace:

```java
if (rs.getBoolean("diploma_emitido")) {
    certificado.emitirDiploma();
}
```

> 💡 **Idea clave.** Este patrón (un dato de la interfaz que **no** va en el constructor y se activa con un método) se repite en todos los casos. En Vivero es `marcarListaParaDespacho()` y en Películas es `marcarReembolsada()`. **Búscalo siempre en el enunciado.**

> ❓ **Pregúntate.** Si olvidas ese `if`, ¿qué se ve en la ventana después de reabrir la aplicación?
>
> CERT-01 aparece con Diploma «No», aunque en MySQL `diploma_emitido` vale 1. La ventana y la tabla ya no coinciden.
