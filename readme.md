# Estudio POO 03 · EA3: aplicaciones de escritorio con base de datos

Ejercicios de práctica para la EA3 de Programación Orientada a Objetos (DSY1102): una aplicación JavaFX ya construida a la que hay que conectar una base de datos **MySQL** mediante el patrón **DAO** (JDBC, sentencias parametrizadas, cierre de recursos y manejo de errores con `PersistenciaException`).

Material de estudio personal creado con apoyo de IA. **No es material oficial** y es solo referencial.

## Cómo está organizado

La rama `main` contiene este índice y la carpeta `docs/` (ver más abajo). **Cada ejercicio vive en sus propias ramas**, que no comparten historia con `main`. Cada rama es un proyecto Maven completo en la raíz del repositorio (Java 21, JavaFX 21). Los nombres siguen el patrón `ejNN-tema_tipo`.

- `ejNN-tema_base`: el punto de partida oficial (paso 0). Es el proyecto que entrega el docente, sin cambios, más el enunciado transcrito (`ENUNCIADO.md`, con sus figuras en `enunciado/`) y un `.gitignore`.
- `ejNN-tema_practice`: una copia de la base donde se sube el avance propio, para no tocar la base.
- `ejNN-tema_solucion`: la solución completa según el enunciado. Lleva un commit por fase y termina con tres commits que dejan el mismo código con distinto nivel de comentarios:
  1. con comentarios detallados (qué hace cada parte y en qué orden se resolvió);
  2. con comentarios mínimos (solo secciones);
  3. sin comentarios.
- `ejNN-SIGLA_Paso0X`: el ejercicio con los pasos anteriores al X ya resueltos, para empezar a practicar desde el paso X. Su primer commit es «inicio paso anterior Y» y el último es «inicio paso X»; entre ambos hay unos pocos commits que desarrollan el paso Y.

## Fases de solución (iguales para todos los ejercicios)

| Fase | Nombre | Archivos, en orden | Rama para practicarla |
|---|---|---|---|
| 0 | Punto de partida | (ninguno: crear la base de datos y ejecutar) | `_base` |
| 1 | Configuración, conexión e integración | `pom.xml` → `ConexionBD` → `XxxDAOMySQL` (esqueleto) → `MainController` | `_base` / `_practice` |
| 2 | Lectura e inserción | `XxxDAOMySQL` (`obtenerTodos`, `insertar`) | `ejNN-SIGLA_Paso02` |
| 3 | Actualización y eliminación | `XxxDAOMySQL` (`actualizar`, `eliminar`) | `ejNN-SIGLA_Paso03` |

Cada ejercicio tiene un **manual de solución** en `docs/manuales/` (Markdown y PDF tamaño carta) que sigue estas fases.

Reglas del juego:

- Las ramas `_base` **no cambian**.
- El avance propio va **solo** en las ramas `_practice`.
- Una `_practice` que sigue en el mismo commit que su `_base` significa «aún no empezada».

Para descargar un ejercicio, cambia a su rama con el selector de ramas de GitHub y usa **Code > Download ZIP**. El ZIP trae solo ese proyecto.

## Ejercicios

| Ejercicio | Sigla | Tema | Base | Práctica | Solución | Pasos |
|---|---|---|---|---|---|---|
| ej01 | EXC | Ruta Austral Excursiones: trekking y kayak (caso en pareja, con Git) | [`ej01-excursiones_base`](../../tree/ej01-excursiones_base) | [`ej01-excursiones_practice`](../../tree/ej01-excursiones_practice) | [`ej01-excursiones_solucion`](../../tree/ej01-excursiones_solucion) | [`ej01-EXC_Paso02`](../../tree/ej01-EXC_Paso02) · [`ej01-EXC_Paso03`](../../tree/ej01-EXC_Paso03) |
| ej02 | CAR | Red Vial: carreteras concesionadas y estatales (caso individual) | [`ej02-carreteras_base`](../../tree/ej02-carreteras_base) | [`ej02-carreteras_practice`](../../tree/ej02-carreteras_practice) | [`ej02-carreteras_solucion`](../../tree/ej02-carreteras_solucion) | pendiente |
| ej03 | CAP | Empresa de Capacitación: cursos certificados y libres (caso individual, creado a partir de la prueba EP2) | [`ej03-capacitacion_base`](../../tree/ej03-capacitacion_base) | [`ej03-capacitacion_practice`](../../tree/ej03-capacitacion_practice) | [`ej03-capacitacion_solucion`](../../tree/ej03-capacitacion_solucion) | [`ej03-CAP_Paso02`](../../tree/ej03-CAP_Paso02) · [`ej03-CAP_Paso03`](../../tree/ej03-CAP_Paso03) |
| ej04 | VIV | Vivero Hojas del Sur: plantas de interior y de exterior (caso individual, creado a partir del modelo EP2 «vivero» de Ejercicios_Varios_PooFx) | [`ej04-vivero_base`](../../tree/ej04-vivero_base) | [`ej04-vivero_practice`](../../tree/ej04-vivero_practice) | [`ej04-vivero_solucion`](../../tree/ej04-vivero_solucion) | [`ej04-VIV_Paso02`](../../tree/ej04-VIV_Paso02) · [`ej04-VIV_Paso03`](../../tree/ej04-VIV_Paso03) |
| ej05 | PEL | Cine Horizonte: funciones regulares y populares (caso individual, creado a partir del modelo EP2 «peliculas» de Ejercicios_Varios_PooFx) | [`ej05-peliculas_base`](../../tree/ej05-peliculas_base) | [`ej05-peliculas_practice`](../../tree/ej05-peliculas_practice) | [`ej05-peliculas_solucion`](../../tree/ej05-peliculas_solucion) | [`ej05-PEL_Paso02`](../../tree/ej05-PEL_Paso02) · [`ej05-PEL_Paso03`](../../tree/ej05-PEL_Paso03) |

## Requisitos para correr un ejercicio

- JDK 21 y Maven (o un IDE con Maven, como IntelliJ o NetBeans).
- MySQL 8. Ejecuta el script `scripts/<tema>_mysql.sql` del ejercicio (crea la base, las tablas y los tipos) y no lo modifiques.
- Completa los datos de conexión en `conexion/ConexionBD.java`. Las soluciones usan `jdbc:mysql://localhost:3306/<base>` con usuario `root` y clave `root`; cámbialos si tu MySQL usa otros.
- Ejecuta la clase `Launcher` o `mvn javafx:run`.

## Carpeta docs/ (solo en main)

- `docs/manuales/`: un manual de solución por ejercicio (Markdown, PDF e imágenes).
- `docs/enunciados/`: los enunciados originales (Word para los existentes, PDF para los nuevos). Se versiona. La transcripción de cada enunciado vive en la raíz de su rama (`ENUNCIADO.md`).

Las ramas de los ejercicios no contienen `docs/`.

| Ejercicio | Manual |
|---|---|
| ej01-excursiones | [Markdown](docs/manuales/ej01-excursiones/MANUAL.md) · [PDF](docs/manuales/ej01-excursiones/ej01_MANUAL.pdf) |
| ej02-carreteras | pendiente |
| ej03-capacitacion | [Markdown](docs/manuales/ej03-capacitacion/MANUAL.md) · [PDF](docs/manuales/ej03-capacitacion/ej03_MANUAL.pdf) |
| ej04-vivero | [Markdown](docs/manuales/ej04-vivero/MANUAL.md) · [PDF](docs/manuales/ej04-vivero/ej04_MANUAL.pdf) |
| ej05-peliculas | [Markdown](docs/manuales/ej05-peliculas/MANUAL.md) · [PDF](docs/manuales/ej05-peliculas/ej05_MANUAL.pdf) |

| Ejercicio | Enunciado original |
|---|---|
| ej01-excursiones | [Word](docs/enunciados/DSY1102_EA3_Caso_Prueba_Pareja_Excursiones_Enunciado.docx) |
| ej02-carreteras | [Word](docs/enunciados/DSY1102_EA3_Caso_Prueba_RedVial_Enunciado.docx) |
| ej03-capacitacion | [PDF](docs/enunciados/DSY1102_EA3_Caso_Prueba_Capacitacion_Enunciado.pdf) |
| ej04-vivero | [PDF](docs/enunciados/DSY1102_EA3_Caso_Prueba_Vivero_Enunciado.pdf) |
| ej05-peliculas | [PDF](docs/enunciados/DSY1102_EA3_Caso_Prueba_Peliculas_Enunciado.pdf) |

## Estado actual

Actualizado el 30-nov-2026.

| Ejercicio | base | practice | solucion | Pasos | Manual |
|---|---|---|---|---|---|
| ej01-excursiones | lista | igual que la base (sin empezar) | lista, probada con MySQL 8 | Paso02 y Paso03 listos | listo |
| ej02-carreteras | lista | igual que la base (sin empezar) | lista, probada con MySQL 8 | pendiente | pendiente |
| ej03-capacitacion | lista (incluye la entrega EP2 original y su corrección) | igual que la base (sin empezar) | lista, probada con MySQL 8 | Paso02 y Paso03 listos | listo |
| ej04-vivero | lista (incluye el modelo EP2 de referencia) | igual que la base (sin empezar) | lista, probada con MySQL 8 | Paso02 y Paso03 listos | listo |
| ej05-peliculas | lista (incluye el modelo EP2 de referencia) | igual que la base (sin empezar) | lista, probada con MySQL 8 | Paso02 y Paso03 listos | listo |
