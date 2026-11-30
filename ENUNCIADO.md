<table>
<colgroup>
<col style="width: 17%" />
<col style="width: 43%" />
<col style="width: 39%" />
</colgroup>
<tbody>
<tr class="odd">
<td colspan="3"><p><strong>Enunciado caso de prueba EA3 (trabajo en pareja)</strong></p>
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
<td><strong>3 bloques</strong></td>
<td>En pareja</td>
<td>IL 3.1 al IL 3.5 + Git/GitHub</td>
</tr>
</tbody>
</table>

|                                  |
|----------------------------------|
| **Condiciones de la evaluación** |

**Del entorno y la entrega**

- El trabajo es en pareja: la colaboración se permite solo entre los dos integrantes. El acceso a internet se limita a GitHub (sitio web y comandos git); no se permite el uso de teléfonos, relojes inteligentes u otros dispositivos externos.

- El programa debe compilar y ejecutarse; una solución que no compile no permite evidenciar ningún indicador de logro. Debe conectarse a la base de datos del laboratorio: sin conexión activa no es posible evidenciar los indicadores asociados al funcionamiento de la aplicación.

- Entrega: uno de los integrantes sube a la actividad habilitada en AVA, antes de que finalice la sesión, un archivo de texto con los nombres de ambos integrantes y el enlace al repositorio de GitHub. Se evalúa el contenido del repositorio en la etiqueta v1.0 (ver sección 4).

- No se aceptan entregas por correo electrónico, USB ni ningún otro medio, ni fuera del horario establecido. Los commits posteriores al término de la sesión no se consideran. La ausencia de entrega en AVA genera automáticamente la nota mínima para ambos integrantes.

**De tu solución**

- El código debe organizarse en clases separadas, respetando las convenciones de Java: PascalCase para clases, camelCase para métodos y atributos.

- Todas las sentencias SQL deben ser parametrizadas, con un marcador (?) para cada valor; no está permitido construirlas uniendo textos con los valores ingresados.

- No deben modificar las clases del modelo, ExcursionDAO, PersistenciaException, Launcher, App ni la vista (main-view.fxml). Pueden crear métodos o clases auxiliares siempre que no contradigan los requerimientos del caso.

- No se admite el uso de herramientas de inteligencia artificial ni de recursos digitales externos. Cualquier indicio de colaboración con otras parejas, uso de IA o plagio implica la anulación inmediata de la evaluación con nota mínima de 1.0 para ambos integrantes.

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

Ruta Austral Excursiones es una agencia de turismo aventura que organiza salidas de trekking y kayak en la Patagonia. Ya cuenta con una aplicación de escritorio de una sola ventana en la que el equipo de operaciones registra, edita y elimina las excursiones programadas. La gerencia decidió guardar la información en una base de datos relacional, para centralizarla y protegerla con reglas de integridad. Ustedes, como equipo de dos desarrolladores, deben construir el acceso a los datos, conectarlo a la aplicación y entregar el trabajo en un repositorio compartido.

El/la docente les entregará un proyecto Maven con la aplicación construida (diagrama siguiente), pero sin una implementación que almacene los datos:

<img src="./enunciado/image1.png" style="width:6in;height:1.94309in" />

- **Modelo:** Excursion, Trekking, Kayak y la interfaz Asegurable; cada excursión tiene un id, que vale 0 mientras no ha sido almacenada. Calculan el valor por persona (Trekking: \$45.000, +30% si incluye guía bilingüe; Kayak: \$60.000, +15% si la duración supera 3 horas) y el valor total (valor por persona por participantes), y rechazan con un mensaje los datos inválidos: código vacío, participantes fuera de 1–30 o distancia no mayor que cero.

- **Acceso a datos y ventana:** ExcursionDAO define cuatro operaciones (obtener todas, insertar, actualizar y eliminar); si una no puede completarse, lanza PersistenciaException y la ventana muestra su mensaje. La ventana (main-view.fxml) y MainController ya gestionan el formulario, la tabla y el área de mensajes, y acceden a los datos solo mediante ExcursionDAO. ConexionBD tiene el método getConnection() y los datos de conexión sin completar. El archivo LEEME.txt describe las operaciones disponibles.

- **Scripts:** la carpeta scripts del proyecto incluye excursiones_mysql.sql y excursiones_oracle.sql. Crean las tablas y los datos iniciales que requiere la aplicación; ejecuten el que corresponda a su motor y no lo modifiquen.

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

Apliquen el patrón MVC con una capa de acceso a datos basada en el patrón DAO. Al inicio de cada tarea se indica la rama de Git en que se desarrolla (detalle en la sección 4):

- **Preparación (rama feature/conexion):** ejecuten el script de su motor y revisen sus tablas, columnas y relaciones. Agreguen en el pom.xml, donde indica el comentario, la dependencia del conector JDBC de su motor y recarguen el proyecto Maven.

- **Conexión (rama feature/conexion):** completen en ConexionBD los datos de conexión del laboratorio (URL, usuario y contraseña) y comprueben que la conexión se abre. Ninguna otra clase debe contener esos datos.

- **DAO (ramas feature/lectura-insercion y feature/actualizacion-eliminacion):** creen una clase que implemente ExcursionDAO sobre la base de datos: obtener todas (cada excursión como objeto de su tipo, trekking o kayak, con todos sus datos e identificador), insertar, actualizar (por identificador) y eliminar (por identificador), incluyendo los datos propios de cada tipo y respetando la integridad del esquema.

- **En todas las operaciones:** las sentencias SQL son parametrizadas; la conexión y los demás recursos se cierran al terminar, incluso si ocurre un error; y si la base de datos falla, la operación lo informa mediante PersistenciaException, indicando qué operación no pudo completarse.

- **Integración (rama feature/integracion):** en MainController, asignen su implementación al atributo dao (marcado con el comentario EA3), sin modificar otra parte del controlador. La ventana y el controlador no deben contener SQL ni datos de conexión.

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

Registren desde la aplicación las siguientes excursiones:

|          |            |                   |                    |                                                             |                               |
|----------|------------|-------------------|--------------------|-------------------------------------------------------------|-------------------------------|
| **Tipo** | **Código** | **Participantes** | **Distancia (km)** | **Datos específicos**                                       | **Valor por persona / total** |
| Trekking | TRK-01     | 8                 | 12.5               | Desnivel: 950 m \| Guía bilingüe: sí \| Seguro incluido: sí | \$58.500 / \$468.000          |
| Trekking | TRK-02     | 12                | 7.0                | Desnivel: 420 m \| Guía bilingüe: no \| Seguro incluido: no | \$45.000 / \$540.000          |
| Kayak    | KAY-01     | 6                 | 9.0                | Duración: 4.5 horas                                         | \$69.000 / \$414.000          |
| Kayak    | KAY-02     | 10                | 5.0                | Duración: 2.0 horas                                         | \$60.000 / \$600.000          |

Luego seleccionen en la tabla la excursión TRK-01, presionen Editar y desmarquen la opción Guía bilingüe (Figura 1):

<img src="./enunciado/image3.png" style="width:6in;height:3.18061in" />

*Figura 1. Edición de los datos de TRK-01.*

Al guardar, la tabla y el área de mensajes muestran el cambio: su valor por persona pasa a \$45.000 y su valor total a \$360.000 (Figura 2):

<img src="./enunciado/image4.png" style="width:6in;height:3.18061in" />

*Figura 2. TRK-01 actualizada.*

**Verificación de almacenamiento:**

- Cierren y reabran la aplicación: deben aparecer las mismas cuatro excursiones, con los cambios realizados en TRK-01.

- Eliminen la excursión KAY-02; al reabrir la aplicación, KAY-02 ya no aparece.

- Inicien la aplicación sin conexión a la base de datos: el área de mensajes informa el problema y la aplicación no se detiene (Figura 3).

- Revisen las tablas desde el cliente de su motor: deben contener exactamente las excursiones que muestra la aplicación.

<img src="./enunciado/image5.png" style="width:6in;height:3.18061in" />

*Figura 3. Aviso por falta de conexión con la base de datos.*

Las imágenes son referenciales: el estilo de la ventana, los mensajes y los identificadores (ID) pueden variar, siempre que los datos y los valores sean correctos.

<table>
<colgroup>
<col style="width: 100%" />
</colgroup>
<tbody>
<tr class="odd">
<td><blockquote>
<p><strong>4. Trabajo colaborativo con Git y GitHub</strong></p>
</blockquote></td>
</tr>
</tbody>
</table>

Desarrollan la solución en pareja sobre un repositorio de GitHub. Cada integrante trabaja desde su propio equipo y con su propia cuenta: el historial del repositorio es la evidencia de la participación de cada uno. Al inicio de la sesión definan quién es el Integrante 1 y quién el Integrante 2.

**Configuración del repositorio**

- **Identidad:** antes de su primer commit, cada integrante configura en su equipo user.name y user.email con su nombre completo y su correo institucional (git config --global).

- **Repositorio (Integrante 1):** crea en GitHub un repositorio privado llamado excursiones-ea3-apellido1-apellido2, agrega como colaboradores a su pareja y a su docente, y sube el proyecto base sin cambios en la rama main, junto con un archivo .gitignore que excluya la carpeta target/ y los archivos del IDE (.idea/, \*.iml, .vscode/). Mensaje del commit: Proyecto base EA3.

- **Clonado (Integrante 2):** acepta la invitación y clona el repositorio en su equipo. Desde aquí, nadie hace commits directamente en main: todo cambio entra mediante una rama y un pull request.

**Ramas y reparto del trabajo**

- **feature/conexion (Integrante 2):** conector en el pom.xml, datos en ConexionBD y la clase DAO creada con sus cuatro operaciones, que por ahora lanzan PersistenciaException con el mensaje "Operación no implementada". Se fusiona antes de crear las dos ramas siguientes.

- **feature/lectura-insercion (Integrante 1):** operaciones obtenerTodos e insertar.

- **feature/actualizacion-eliminacion (Integrante 2):** operaciones actualizar y eliminar. Esta rama y la anterior se trabajan en paralelo, a partir de main con feature/conexion ya fusionada.

- **feature/integracion (Integrante 1):** asignación del DAO en MainController, verificación con los datos de prueba de la sección 3 y archivo README.md.

**Pull requests, commits y cierre**

- **Pull requests:** cada rama se integra a main mediante un pull request con un título y una descripción de lo que agrega. Lo revisa el otro integrante, que deja al menos un comentario o una aprobación antes de fusionarlo. Si al fusionar aparece un conflicto, lo resuelve quien abrió el pull request, conservando el trabajo de ambos.

- **Commits:** cada commit agrupa un cambio con sentido propio y su mensaje describe qué cambia (por ejemplo, Implementa obtenerTodos con PreparedStatement). No se aceptan mensajes genéricos como cambios, avance o final. Cada integrante debe registrar al menos tres commits propios.

- **README.md:** indica el nombre de ambos integrantes, el motor de base de datos utilizado, los pasos para crear la base de datos y ejecutar la aplicación, y qué ramas desarrolló cada integrante.

- **Seguridad:** en el repositorio solo pueden quedar las credenciales del laboratorio; nunca suban contraseñas o datos personales.

- **Cierre:** con todas las ramas fusionadas y la aplicación funcionando desde main, crean la etiqueta v1.0 sobre el último commit de main y la suben a GitHub (git tag v1.0 y git push origin v1.0). Esa etiqueta es la versión que se evalúa.
