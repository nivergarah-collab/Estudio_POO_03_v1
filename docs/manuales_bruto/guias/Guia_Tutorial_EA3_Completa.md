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
