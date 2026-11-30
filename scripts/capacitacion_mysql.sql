-- =====================================================================
-- Empresa de Capacitación - Base de datos (MySQL 8)
-- Crea la base de datos capacitacion, sus tablas y los datos iniciales.
-- Ejecuta el script completo. No lo modifiques.
-- =====================================================================

DROP DATABASE IF EXISTS capacitacion;
CREATE DATABASE capacitacion CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE capacitacion;

-- Catálogo de tipos
CREATE TABLE tipo_curso (
    id_tipo      INT          NOT NULL,
    descripcion  VARCHAR(30)  NOT NULL,
    CONSTRAINT pk_tipo_curso PRIMARY KEY (id_tipo),
    CONSTRAINT uq_tipo_curso_descripcion UNIQUE (descripcion)
);

-- Registros.
-- entidad_certificadora, evaluacion_al_dia, diploma_emitido se usan solo
-- para cursos certificados; inscritos se usa solo para cursos libres.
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
    CONSTRAINT pk_curso PRIMARY KEY (id),
    CONSTRAINT fk_curso_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_curso (id_tipo),
    CONSTRAINT ck_curso_duracion_horas CHECK (duracion_horas BETWEEN 4 AND 200),
    CONSTRAINT ck_curso_cupo_maximo CHECK (cupo_maximo > 0),
    CONSTRAINT ck_curso_inscritos CHECK (inscritos >= 0)
);

-- Datos iniciales
INSERT INTO tipo_curso (id_tipo, descripcion) VALUES (1, 'Certificado');
INSERT INTO tipo_curso (id_tipo, descripcion) VALUES (2, 'Libre');
