-- =====================================================================
-- Un Rapidín - Base de datos (MySQL 8)
-- =====================================================================

DROP DATABASE IF EXISTS comida;
CREATE DATABASE comida CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE comida;

CREATE TABLE tipo_comida (
                             id_tipo      INT          NOT NULL,
                             descripcion  VARCHAR(20)  NOT NULL,
                             CONSTRAINT pk_tipo_comida PRIMARY KEY (id_tipo),
                             CONSTRAINT uq_tipo_comida_descripcion UNIQUE (descripcion)
);

CREATE TABLE categoria (
                           id            INT           NOT NULL AUTO_INCREMENT,
                           nombre        VARCHAR(50)   NOT NULL,
                           descripcion   VARCHAR(150)  NOT NULL DEFAULT '',
                           CONSTRAINT pk_categoria PRIMARY KEY (id),
                           CONSTRAINT uq_categoria_nombre UNIQUE (nombre)
);

CREATE TABLE comida (
                        id                    INT           NOT NULL AUTO_INCREMENT,
                        id_tipo               INT           NOT NULL,
                        codigo                VARCHAR(10)   NOT NULL,
                        nombre                VARCHAR(50)   NOT NULL,
                        precio_base           DECIMAL(10,2) NOT NULL,
                        id_categoria          INT           NOT NULL,
                        estado                VARCHAR(20)   NOT NULL DEFAULT 'Disponible',
                        tipo_salchicha        VARCHAR(50)   NULL,
                        tipo_carne            VARCHAR(50)   NULL,
                        cantidad_medallones   INT           NULL,
                        con_extra             BOOLEAN       NOT NULL DEFAULT FALSE,
                        con_tomate            BOOLEAN       NOT NULL DEFAULT FALSE,
                        CONSTRAINT pk_comida PRIMARY KEY (id),
                        CONSTRAINT uq_comida_codigo UNIQUE (codigo),
                        CONSTRAINT fk_comida_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_comida (id_tipo),
                        CONSTRAINT fk_comida_categoria FOREIGN KEY (id_categoria) REFERENCES categoria (id),
                        CONSTRAINT ck_comida_precio_base CHECK (precio_base >= 1),
                        CONSTRAINT ck_comida_estado CHECK (estado IN ('Disponible', 'En preparación', 'Agotado')),
                        CONSTRAINT ck_comida_salchicha CHECK (tipo_salchicha IS NULL OR tipo_salchicha IN ('Vienesa', 'Alemana', 'Vegetariana')),
                        CONSTRAINT ck_comida_carne CHECK (tipo_carne IS NULL OR tipo_carne IN ('Vacuno', 'Pollo', 'Veggie')),
                        CONSTRAINT ck_comida_medallones CHECK (cantidad_medallones IS NULL OR cantidad_medallones BETWEEN 1 AND 3),
                        CONSTRAINT ck_comida_campos_por_tipo CHECK (
                            (id_tipo = 1 AND tipo_salchicha IS NOT NULL
                                AND tipo_carne IS NULL AND cantidad_medallones IS NULL)
                                OR
                            (id_tipo = 2 AND tipo_carne IS NOT NULL AND cantidad_medallones IS NOT NULL
                                AND tipo_salchicha IS NULL)
                            )
);

INSERT INTO tipo_comida (id_tipo, descripcion) VALUES (1, 'Completo');
INSERT INTO tipo_comida (id_tipo, descripcion) VALUES (2, 'Hamburguesa');

INSERT INTO categoria (nombre, descripcion) VALUES ('Promociones', 'Combos y ofertas vigentes');
INSERT INTO categoria (nombre, descripcion) VALUES ('Menú diario', 'Comidas disponibles todos los días');
INSERT INTO categoria (nombre, descripcion) VALUES ('A la carta', 'Preparaciones hechas al momento');