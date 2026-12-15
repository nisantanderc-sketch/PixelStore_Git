DROP DATABASE IF EXISTS pixelstore;
CREATE DATABASE pixelstore CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE pixelstore;

CREATE TABLE tipo_videojuego (
    id_tipo      INT          NOT NULL,
    descripcion  VARCHAR(20)  NOT NULL,
    CONSTRAINT pk_tipo_videojuego PRIMARY KEY (id_tipo),
    CONSTRAINT uq_tipo_videojuego_desc UNIQUE (descripcion)
);

CREATE TABLE estado_videojuego (
    id_estado    INT          NOT NULL,
    descripcion  VARCHAR(20)  NOT NULL,
    orden        INT          NOT NULL,
    CONSTRAINT pk_estado_videojuego PRIMARY KEY (id_estado),
    CONSTRAINT uq_estado_videojuego_desc UNIQUE (descripcion)
);

CREATE TABLE proveedor (
    id_proveedor INT          NOT NULL AUTO_INCREMENT,
    rut          VARCHAR(12)  NOT NULL,
    nombre       VARCHAR(80)  NOT NULL,
    telefono     VARCHAR(15)  NOT NULL,
    CONSTRAINT pk_proveedor PRIMARY KEY (id_proveedor),
    CONSTRAINT uq_proveedor_rut UNIQUE (rut)
);

CREATE TABLE videojuego (
    codigo                VARCHAR(8)    NOT NULL,
    id_tipo               INT           NOT NULL,
    id_estado             INT           NOT NULL,
    id_proveedor          INT           NOT NULL,
    titulo                VARCHAR(80)   NOT NULL,
    anio_lanzamiento      INT           NOT NULL,
    precio_base           DECIMAL(10,2) NOT NULL,
    plataforma            VARCHAR(30)   NULL,
    caja_original         BOOLEAN       NULL,
    tamano_gb             DECIMAL(6,2)  NULL,
    requiere_suscripcion  BOOLEAN       NULL,
    CONSTRAINT pk_videojuego PRIMARY KEY (codigo),
    CONSTRAINT fk_videojuego_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_videojuego (id_tipo),
    CONSTRAINT fk_videojuego_estado FOREIGN KEY (id_estado) REFERENCES estado_videojuego (id_estado),
    CONSTRAINT fk_videojuego_proveedor FOREIGN KEY (id_proveedor) REFERENCES proveedor (id_proveedor),
    CONSTRAINT ck_videojuego_anio CHECK (anio_lanzamiento BETWEEN 1980 AND 2026),
    CONSTRAINT ck_videojuego_precio CHECK (precio_base > 0)
);

INSERT INTO tipo_videojuego (id_tipo, descripcion) VALUES (1, 'Físico');
INSERT INTO tipo_videojuego (id_tipo, descripcion) VALUES (2, 'Digital');

INSERT INTO estado_videojuego (id_estado, descripcion, orden) VALUES (1, 'Disponible', 1);
INSERT INTO estado_videojuego (id_estado, descripcion, orden) VALUES (2, 'Reservado', 2);
INSERT INTO estado_videojuego (id_estado, descripcion, orden) VALUES (3, 'Vendido', 3);

INSERT INTO proveedor (rut, nombre, telefono) VALUES ('76.123.456-7', 'DistriGames Chile', '912345678');
INSERT INTO proveedor (rut, nombre, telefono) VALUES ('77.987.654-3', 'Nexo Digital SpA', '987654321');
INSERT INTO proveedor (rut, nombre, telefono) VALUES ('76.555.444-2', 'Andes Retro Import', '955443322');

INSERT INTO videojuego (codigo, id_tipo, id_estado, id_proveedor, titulo, anio_lanzamiento, precio_base, plataforma, caja_original, tamano_gb, requiere_suscripcion)
VALUES ('VID-1001', 1, 1, 1, 'The Legend of Zelda: Tears of the Kingdom', 2023, 54990, 'Nintendo Switch', TRUE, NULL, NULL);

INSERT INTO videojuego (codigo, id_tipo, id_estado, id_proveedor, titulo, anio_lanzamiento, precio_base, plataforma, caja_original, tamano_gb, requiere_suscripcion)
VALUES ('VID-1002', 2, 1, 2, 'Elden Ring: Shadow of the Erdtree', 2024, 39990, NULL, NULL, 65.50, FALSE);

INSERT INTO videojuego (codigo, id_tipo, id_estado, id_proveedor, titulo, anio_lanzamiento, precio_base, plataforma, caja_original, tamano_gb, requiere_suscripcion)
VALUES ('VID-1003', 1, 2, 3, 'God of War Ragnarök', 2022, 49990, 'PS5', FALSE, NULL, NULL);
