<table>
<colgroup>
<col style="width: 17%" />
<col style="width: 43%" />
<col style="width: 39%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="3"><p><strong>Enunciado caso de prueba EA3 · Capacitación</strong></p>
<p><strong>Programación Orientada a Objetos</strong></p></td>
</tr>
<tr class="even">
<td><strong>Sigla</strong></td>
<td><strong>Asignatura</strong></td>
<td><strong>Experiencia de Aprendizaje</strong></td>
</tr>
<tr class="odd">
<td><strong>DSY1102</strong></td>
<td>Programación Orientada a Objetos</td>
<td>EA3: Integración de Aplicaciones de Escritorio con Base de Datos</td>
</tr>
<tr class="even">
<td><strong>Tiempo</strong></td>
<td><strong>Modalidad de Trabajo</strong></td>
<td><strong>Indicadores de logro</strong></td>
</tr>
<tr class="odd">
<td><strong>80 minutos</strong></td>
<td>Individual</td>
<td>IL 3.1 al IL 3.5</td>
</tr>
</tbody>
</table>

|                                  |
|----------------------------------|
| **Condiciones de la evaluación** |

**Del entorno y la entrega**

- La evaluación es individual: no se permite colaboración entre estudiantes, acceso a internet ni el uso de teléfonos, relojes inteligentes u otros dispositivos externos.

- El programa debe compilar y ejecutarse; una solución que no compile no permite evidenciar ningún indicador de logro. Debe conectarse a la base de datos del laboratorio: sin conexión activa no es posible evidenciar los indicadores asociados al funcionamiento de la aplicación.

- Entrega: comprime el proyecto completo en un único archivo ZIP con tu nombre completo, sin espacios ni tildes (ejemplo: Juan_Perez_Lopez.zip), y súbelo a la actividad habilitada en AVA antes de que finalicen los 80 minutos de desarrollo.

- No se aceptan entregas por correo electrónico, USB ni ningún otro medio, ni fuera del horario establecido. La ausencia de entrega en AVA genera automáticamente la nota mínima.

**De tu solución**

- El código debe organizarse en clases separadas, respetando las convenciones de Java: PascalCase para clases, camelCase para métodos y atributos.

- Todas las sentencias SQL deben ser parametrizadas, con un marcador (?) para cada valor; no está permitido construirlas uniendo textos con los valores ingresados.

- No debes modificar las clases del modelo, CursoDAO, PersistenciaException, Launcher, App ni la vista (main-view.fxml). Puedes crear métodos o clases auxiliares siempre que no contradigan los requerimientos del caso.

- No se admite el uso de herramientas de inteligencia artificial ni de recursos digitales externos. Cualquier indicio de colaboración no autorizada, uso de IA o plagio implica la anulación inmediata de la evaluación con nota mínima de 1.0.

<table>
<colgroup>
<col style="width: 100%" />
</colgroup>
<tbody>
<tr class="odd">
<td><blockquote>
<p><strong>1. Contexto del caso</strong></p>
</blockquote></td>
</tr>
</tbody>
</table>

Una empresa de capacitación ya cuenta con una aplicación de escritorio de una sola ventana en la que su equipo académico registra, edita y elimina los cursos que imparte, certificados y libres. La gerencia decidió guardar la información en una base de datos relacional, para centralizarla y protegerla con reglas de integridad. Tu tarea es construir el acceso a los datos y conectarlo a la aplicación.

El/la docente te entregará un proyecto Maven con la aplicación construida (diagrama siguiente), pero sin una implementación que almacene los datos:

<img src="./enunciado/image1.png" style="width:6in;height:2.21144in" />

- **Modelo:** Curso, CursoCertificado, CursoLibre y la interfaz ConDiploma, que implementa CursoCertificado; cada curso tiene un id, que vale 0 mientras no ha sido almacenado. Calculan el costo del curso (Certificado: \$85.000, +20% si la evaluación final no está al día; Libre: \$45.000, +10% si los inscritos superan 20) y rechazan con un mensaje los datos inválidos: código vacío, duración fuera de 4–200 horas, cupo máximo no mayor que cero, entidad certificadora vacía o inscritos negativos. El dato de la interfaz ConDiploma (diploma emitido) no forma parte del constructor de CursoCertificado: un curso nuevo parte sin diploma y se registra con el método emitirDiploma().

- **Acceso a datos y ventana:** CursoDAO define cuatro operaciones (obtener todos, insertar, actualizar y eliminar); si una no puede completarse, lanza PersistenciaException y la ventana muestra su mensaje. La ventana (main-view.fxml) y MainController ya gestionan el formulario, la tabla y el área de mensajes, y acceden a los datos solo mediante CursoDAO. ConexionBD tiene el método getConnection() y los datos de conexión sin completar. El archivo LEEME.txt describe las operaciones disponibles.

- **Scripts:** la carpeta scripts del proyecto incluye capacitacion_mysql.sql y capacitacion_oracle.sql. Crean las tablas y los datos iniciales que requiere la aplicación; ejecuta el que corresponda a tu motor y no lo modifiques.

<table>
<colgroup>
<col style="width: 100%" />
</colgroup>
<tbody>
<tr class="odd">
<td><blockquote>
<p><strong>2. Trabajo a realizar</strong></p>
</blockquote></td>
</tr>
</tbody>
</table>

Aplica el patrón MVC con una capa de acceso a datos basada en el patrón DAO:

- **Preparación:** ejecuta el script de tu motor y revisa sus tablas, columnas y relaciones. Agrega en el pom.xml, donde indica el comentario, la dependencia del conector JDBC de tu motor y recarga el proyecto Maven.

- **Conexión:** completa en ConexionBD los datos de conexión de tu laboratorio (URL, usuario y contraseña) y comprueba que la conexión se abre. Ninguna otra clase debe contener esos datos.

- **DAO:** crea una clase que implemente CursoDAO sobre la base de datos: obtener todos (cada curso como objeto de su tipo, certificado o libre, con todos sus datos, incluido el diploma emitido, e identificador), insertar, actualizar (por identificador) y eliminar (por identificador), incluyendo los datos propios de cada tipo y respetando la integridad del esquema.

- **En todas las operaciones:** las sentencias SQL son parametrizadas; la conexión y los demás recursos se cierran al terminar, incluso si ocurre un error; y si la base de datos falla, la operación lo informa mediante PersistenciaException, indicando qué operación no pudo completarse.

- **Integración:** en MainController, asigna tu implementación al atributo dao (marcado con el comentario EA3), sin modificar otra parte del controlador. La ventana y el controlador no deben contener SQL ni datos de conexión.

- **Comportamiento esperado:** al iniciar, la tabla muestra lo almacenado (vacía y sin errores si no hay registros); registrar, editar o eliminar modifica la base de datos y la tabla lo refleja de inmediato; y si no hay conexión, el área de mensajes informa el problema y la aplicación no se detiene ni muestra errores por consola.

<table>
<colgroup>
<col style="width: 100%" />
</colgroup>
<tbody>
<tr class="odd">
<td><blockquote>
<p><strong>3. Datos de prueba y resultado esperado</strong></p>
</blockquote></td>
</tr>
</tbody>
</table>

Registra desde la aplicación los siguientes cursos:

|                 |            |                  |          |                                                                  |                |
|-----------------|------------|------------------|----------|------------------------------------------------------------------|----------------|
| **Tipo**        | **Código** | **Duración (h)** | **Cupo** | **Datos específicos**                                            | **Costo**      |
| Certificado     | CERT-01    | 40               | 25       | Entidad: SENCE \| Evaluación al día: sí \| Diploma emitido: sí  | \$85.000       |
| Certificado     | CERT-02    | 60               | 30       | Entidad: ChileValora \| Evaluación al día: no \| Diploma emitido: no | \$102.000 |
| Libre           | LIB-01     | 12               | 40       | Inscritos: 35                                                    | \$49.500       |
| Libre           | LIB-02     | 8                | 20       | Inscritos: 15                                                    | \$45.000       |

Luego selecciona en la tabla el curso CERT-02, presiona Editar y marca que su evaluación final está al día (Figura 1):

<img src="./enunciado/image3.png" style="width:6in;height:3.18016in" />

*Figura 1. Edición de los datos de CERT-02.*

Al guardar, la tabla y el área de mensajes muestran el cambio: su costo pasa a \$85.000 y su diploma sigue en No (Figura 2):

<img src="./enunciado/image4.png" style="width:6in;height:3.18016in" />

*Figura 2. CERT-02 actualizado.*

**Verificación de almacenamiento:**

- Cierra y reabre la aplicación: deben aparecer los mismos cuatro cursos, con los cambios realizados en CERT-02; la columna Diploma muestra Sí para CERT-01 y No para CERT-02.

- Elimina el curso LIB-02; al reabrir la aplicación, LIB-02 ya no aparece.

- Inicia la aplicación sin conexión a la base de datos: el área de mensajes informa el problema y la aplicación no se detiene (Figura 3).

- Revisa las tablas desde el cliente de tu motor: deben contener exactamente los cursos que muestra la aplicación, incluido el valor de diploma emitido de cada curso certificado.

<img src="./enunciado/image5.png" style="width:6in;height:3.18016in" />

*Figura 3. Aviso por falta de conexión con la base de datos.*

Las imágenes son referenciales: el estilo de la ventana y los identificadores (ID) pueden variar, siempre que los datos y los costos sean correctos.
