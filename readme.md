# Estudio POO 03 · EA3: aplicaciones de escritorio con base de datos

Ejercicios de práctica para la EA3 de Programación Orientada a Objetos (DSY1102): una aplicación JavaFX ya construida a la que hay que conectar una base de datos **MySQL** mediante el patrón **DAO** (JDBC, sentencias parametrizadas, cierre de recursos y manejo de errores con `PersistenciaException`).

Material de estudio personal creado con apoyo de IA. **No es material oficial** y es solo referencial.

## Cómo está organizado

La rama `main` solo contiene este índice. **Cada ejercicio vive en sus propias ramas**, que no comparten historia con `main`. Cada rama es un proyecto Maven completo en la raíz del repositorio (Java 21, JavaFX 21). Los nombres siguen el patrón `ejNN-tema_tipo`.

- `ejNN-tema_base`: el punto de partida oficial (paso 0). Es el proyecto que entrega el docente, sin cambios, más el enunciado (`ENUNCIADO.md` y el `.docx` original en `enunciado/`) y un `.gitignore`.
- `ejNN-tema_practice`: una copia de la base donde se sube el avance propio, para no tocar la base.
- `ejNN-tema_solucion`: la solución completa según el enunciado. Lleva un commit por fase y termina con tres commits que dejan el mismo código con distinto nivel de comentarios:
  1. con comentarios detallados (qué hace cada parte y en qué orden se resolvió);
  2. con comentarios mínimos (solo secciones);
  3. sin comentarios.
- `SIGLA_Paso0X_practice`: el ejercicio con los pasos anteriores al X ya resueltos, para empezar a practicar desde el paso X. Su primer commit es «inicio paso anterior Y» y el último es «inicio paso X».

Reglas del juego:

- Las ramas `_base` **no cambian**.
- El avance propio va **solo** en las ramas `_practice`.
- Una `_practice` que sigue en el mismo commit que su `_base` significa «aún no empezada».

Para descargar un ejercicio, cambia a su rama con el selector de ramas de GitHub y usa **Code > Download ZIP**. El ZIP trae solo ese proyecto.

## Ejercicios

| Ejercicio | Sigla | Tema | Base | Práctica | Solución | Pasos |
|---|---|---|---|---|---|---|
| ej01 | EXC | Ruta Austral Excursiones: trekking y kayak (caso en pareja, con Git) | [`ej01-excursiones_base`](../../tree/ej01-excursiones_base) | [`ej01-excursiones_practice`](../../tree/ej01-excursiones_practice) | pendiente | pendiente |
| ej02 | CAR | Red Vial: carreteras concesionadas y estatales (caso individual) | [`ej02-carreteras_base`](../../tree/ej02-carreteras_base) | [`ej02-carreteras_practice`](../../tree/ej02-carreteras_practice) | pendiente | pendiente |

## Requisitos para correr un ejercicio

- JDK 21 y Maven (o un IDE con Maven, como IntelliJ o NetBeans).
- MySQL 8. Ejecuta el script `scripts/<tema>_mysql.sql` del ejercicio (crea la base, las tablas y los tipos) y no lo modifiques.
- Completa los datos de conexión en `conexion/ConexionBD.java`.
- Ejecuta la clase `Launcher` o `mvn javafx:run`.

## Estado actual

Actualizado el 29-nov-2026.

| Ejercicio | base | practice | solucion | Pasos |
|---|---|---|---|---|
| ej01-excursiones | lista | igual que la base (sin empezar) | pendiente | pendiente |
| ej02-carreteras | lista | igual que la base (sin empezar) | pendiente | pendiente |
