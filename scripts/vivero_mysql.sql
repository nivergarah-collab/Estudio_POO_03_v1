-- =====================================================================
-- Vivero Hojas del Sur - Base de datos (MySQL 8)
-- Crea la base de datos vivero, sus tablas y los datos iniciales.
-- Ejecuta el script completo. No lo modifiques.
-- =====================================================================

DROP DATABASE IF EXISTS vivero;
CREATE DATABASE vivero CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE vivero;

-- Catálogo de tipos
CREATE TABLE tipo_planta (
    id_tipo      INT          NOT NULL,
    descripcion  VARCHAR(30)  NOT NULL,
    CONSTRAINT pk_tipo_planta PRIMARY KEY (id_tipo),
    CONSTRAINT uq_tipo_planta_descripcion UNIQUE (descripcion)
);

-- Registros.
-- volumen_maceta_litros se usa solo para plantas de interior;
-- especie, resistente_heladas, lista_para_despacho se usan solo para plantas de exterior.
CREATE TABLE planta (
    id                     INT           NOT NULL AUTO_INCREMENT,
    id_tipo                INT           NOT NULL,
    nombre                 VARCHAR(100)  NOT NULL,
    altura_cm              INT           NOT NULL,
    cantidad               INT           NOT NULL,
    volumen_maceta_litros  DECIMAL(6,2)  NULL,
    especie                VARCHAR(100)  NULL,
    resistente_heladas     BOOLEAN       NULL,
    lista_para_despacho    BOOLEAN       NULL,
    CONSTRAINT pk_planta PRIMARY KEY (id),
    CONSTRAINT fk_planta_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_planta (id_tipo),
    CONSTRAINT ck_planta_altura_cm CHECK (altura_cm BETWEEN 1 AND 300),
    CONSTRAINT ck_planta_cantidad CHECK (cantidad BETWEEN 1 AND 500),
    CONSTRAINT ck_planta_volumen_maceta_litros CHECK (volumen_maceta_litros > 0)
);

-- Datos iniciales
INSERT INTO tipo_planta (id_tipo, descripcion) VALUES (1, 'Interior');
INSERT INTO tipo_planta (id_tipo, descripcion) VALUES (2, 'Exterior');
