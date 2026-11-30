-- =====================================================================
-- Cine Horizonte - Base de datos (MySQL 8)
-- Crea la base de datos peliculas, sus tablas y los datos iniciales.
-- Ejecuta el script completo. No lo modifiques.
-- =====================================================================

DROP DATABASE IF EXISTS peliculas;
CREATE DATABASE peliculas CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE peliculas;

-- Catálogo de tipos
CREATE TABLE tipo_funcion (
    id_tipo      INT          NOT NULL,
    descripcion  VARCHAR(30)  NOT NULL,
    CONSTRAINT pk_tipo_funcion PRIMARY KEY (id_tipo),
    CONSTRAINT uq_tipo_funcion_descripcion UNIQUE (descripcion)
);

-- Registros.
-- sala, es_3d se usan solo para funciones regulares;
-- distribuidora, dias_en_cartelera, reembolsada se usan solo para funciones populares.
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
    reembolsada        BOOLEAN       NULL,
    CONSTRAINT pk_funcion PRIMARY KEY (id),
    CONSTRAINT fk_funcion_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_funcion (id_tipo),
    CONSTRAINT ck_funcion_duracion_min CHECK (duracion_min BETWEEN 60 AND 240),
    CONSTRAINT ck_funcion_entradas CHECK (entradas BETWEEN 1 AND 300),
    CONSTRAINT ck_funcion_dias_en_cartelera CHECK (dias_en_cartelera BETWEEN 0 AND 365)
);

-- Datos iniciales
INSERT INTO tipo_funcion (id_tipo, descripcion) VALUES (1, 'Función regular');
INSERT INTO tipo_funcion (id_tipo, descripcion) VALUES (2, 'Función popular');
