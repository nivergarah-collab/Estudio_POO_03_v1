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

Cada ejercicio tiene un **manual de solución** que sigue estas fases: en `docs/manuales_compendio/` están todos los PDF juntos, y en `docs/manuales_bruto/` las fuentes (Markdown, PDF e imágenes).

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
| ej06 | PAT | Clínica Veterinaria PataVerde: perros y gatos (taller 07 de la tutoría, caso individual; la base es el proyecto PataVerde_EP3_Base tal cual lo entregó el docente) | [`ej06-pataverde_base`](../../tree/ej06-pataverde_base) | [`ej06-pataverde_practice`](../../tree/ej06-pataverde_practice) | [`ej06-pataverde_solucion`](../../tree/ej06-pataverde_solucion) | [`ej06-PAT_Paso02`](../../tree/ej06-PAT_Paso02) · [`ej06-PAT_Paso03`](../../tree/ej06-PAT_Paso03) |

## Requisitos para correr un ejercicio

- JDK 21 y Maven (o un IDE con Maven, como IntelliJ o NetBeans).
- MySQL 8. Ejecuta el script `scripts/<tema>_mysql.sql` del ejercicio (crea la base, las tablas y los tipos) y no lo modifiques.
- Completa los datos de conexión en `conexion/ConexionBD.java`. Las soluciones usan `jdbc:mysql://localhost:3306/<base>` con usuario `root` y clave `root`; cámbialos si tu MySQL usa otros.
- Ejecuta la clase `Launcher` o `mvn javafx:run`.

## Carpeta docs/ (solo en main)

- `docs/manuales_compendio/`: **solo PDF, todos sueltos en la carpeta**: el manual de cada ejercicio (`ejNN_MANUAL.pdf`) y la guía tutorial EA3 (completa y en tres partes). Es la carpeta para leer o descargar.
- `docs/manuales_bruto/`: las fuentes. Una subcarpeta por ejercicio (`MANUAL.md`, `ejNN_MANUAL.pdf` e `img/`) y `guias/` con la guía tutorial en Markdown y PDF.
- `docs/enunciados/`: los enunciados originales (Word para los existentes, PDF para los nuevos). Se versiona. La transcripción de cada enunciado vive en la raíz de su rama (`ENUNCIADO.md`).

Las ramas de los ejercicios no contienen `docs/`.

| Ejercicio | Manual |
|---|---|
| ej01-excursiones | [Markdown](docs/manuales_bruto/ej01-excursiones/MANUAL.md) · [PDF](docs/manuales_bruto/ej01-excursiones/ej01_MANUAL.pdf) |
| ej02-carreteras | pendiente |
| ej03-capacitacion | [Markdown](docs/manuales_bruto/ej03-capacitacion/MANUAL.md) · [PDF](docs/manuales_bruto/ej03-capacitacion/ej03_MANUAL.pdf) |
| ej04-vivero | [Markdown](docs/manuales_bruto/ej04-vivero/MANUAL.md) · [PDF](docs/manuales_bruto/ej04-vivero/ej04_MANUAL.pdf) |
| ej05-peliculas | [Markdown](docs/manuales_bruto/ej05-peliculas/MANUAL.md) · [PDF](docs/manuales_bruto/ej05-peliculas/ej05_MANUAL.pdf) |
| ej06-pataverde | [Markdown v2](docs/manuales_bruto/ej06-pataverde/MANUAL_v2.md) (formato por fases y pasos; sin PDF) |

**Guía tutorial EA3** (basada en ej03-capacitacion; enseña JDBC, DAO, los conceptos de Java de las soluciones, cómo adaptar a otro caso, ejercicios en papel y plantilla para memorizar). La versión completa es la unión de las tres partes, con el mismo texto y código.

| Documento | Archivos |
|---|---|
| Guía completa (83 págs.) | [Markdown](docs/manuales_bruto/guias/Guia_Tutorial_EA3_Completa.md) · [PDF](docs/manuales_compendio/Guia_Tutorial_EA3_Completa.pdf) |
| Parte 1 · Fundamentos (módulos 1–4) | [Markdown](docs/manuales_bruto/guias/Guia_EA3_Parte1_Fundamentos.md) · [PDF](docs/manuales_compendio/Guia_EA3_Parte1_Fundamentos.pdf) |
| Parte 2 · JDBC, DAO y Capacitación (módulos 5–11) | [Markdown](docs/manuales_bruto/guias/Guia_EA3_Parte2_JDBC_DAO_Capacitacion.md) · [PDF](docs/manuales_compendio/Guia_EA3_Parte2_JDBC_DAO_Capacitacion.pdf) |
| Parte 3 · Adaptar, ejercicios y plantilla (módulos 12–15) | [Markdown](docs/manuales_bruto/guias/Guia_EA3_Parte3_Adaptar_Ejercicios_Plantilla.md) · [PDF](docs/manuales_compendio/Guia_EA3_Parte3_Adaptar_Ejercicios_Plantilla.pdf) |

| Ejercicio | Enunciado original |
|---|---|
| ej01-excursiones | [Word](docs/enunciados/DSY1102_EA3_Caso_Prueba_Pareja_Excursiones_Enunciado.docx) |
| ej02-carreteras | [Word](docs/enunciados/DSY1102_EA3_Caso_Prueba_RedVial_Enunciado.docx) |
| ej03-capacitacion | [PDF](docs/enunciados/DSY1102_EA3_Caso_Prueba_Capacitacion_Enunciado.pdf) |
| ej04-vivero | [PDF](docs/enunciados/DSY1102_EA3_Caso_Prueba_Vivero_Enunciado.pdf) |
| ej05-peliculas | [PDF](docs/enunciados/DSY1102_EA3_Caso_Prueba_Peliculas_Enunciado.pdf) |
| ej06-pataverde | [Word](docs/enunciados/DSY1102_EA3_Taller07_PataVerde_Enunciado.docx) · [PDF](docs/enunciados/DSY1102_EA3_Taller07_PataVerde_Enunciado.pdf) |

## Estado actual

Actualizado el 1-dic-2026.

| Ejercicio | base | practice | solucion | Pasos | Manual |
|---|---|---|---|---|---|
| ej01-excursiones | lista | igual que la base (sin empezar) | lista, probada con MySQL 8 | Paso02 y Paso03 listos | listo |
| ej02-carreteras | lista | igual que la base (sin empezar) | lista, probada con MySQL 8 | pendiente | pendiente |
| ej03-capacitacion | lista (incluye la entrega EP2 original y su corrección) | igual que la base (sin empezar) | lista, probada con MySQL 8 | Paso02 y Paso03 listos | listo |
| ej04-vivero | lista (incluye el modelo EP2 de referencia) | igual que la base (sin empezar) | lista, probada con MySQL 8 | Paso02 y Paso03 listos | listo |
| ej05-peliculas | lista (incluye el modelo EP2 de referencia) | igual que la base (sin empezar) | lista, probada con MySQL 8 | Paso02 y Paso03 listos | listo |
| ej06-pataverde | lista (proyecto del docente sin cambios, más el enunciado transcrito) | igual que la base (sin empezar) | lista, probada con MySQL 8 | Paso02 y Paso03 listos | listo (v2, solo Markdown) |
