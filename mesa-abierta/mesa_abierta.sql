CREATE DATABASE mesa_abierta ;
USE mesa_abierta;

-- 1. Catálogo de tipos de actividad
CREATE TABLE tipo_actividad (
    id_tipo INT NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(30) NOT NULL,
    CONSTRAINT pk_tipo_actividad PRIMARY KEY (id_tipo),
    CONSTRAINT uq_tipo_actividad_nombre UNIQUE (nombre)
);

-- 2. Catálogo de estados cerrados (en el orden definido por C6)
CREATE TABLE estado_actividad (
    id_estado INT NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(30) NOT NULL,
    orden INT NOT NULL,
    CONSTRAINT pk_estado_actividad PRIMARY KEY (id_estado),
    CONSTRAINT uq_estado_actividad_nombre UNIQUE (nombre)
);

-- 3. Entidad relacionada (C4): Grupo u organización solicitante (1:N)
CREATE TABLE grupo_solicitante (
    id INT NOT NULL AUTO_INCREMENT,
    codigo VARCHAR(20) NOT NULL,
    nombre VARCHAR(120) NOT NULL,
    CONSTRAINT pk_grupo_solicitante PRIMARY KEY (id),
    CONSTRAINT uq_grupo_codigo UNIQUE (codigo)
);

-- 4. Tabla principal: ActividadMesa (C1, C5, C6)
CREATE TABLE actividad_mesa (
    codigo VARCHAR(8) NOT NULL,
    id_tipo INT NOT NULL,
    id_estado INT NOT NULL,
    id_grupo INT NOT NULL,
    descripcion VARCHAR(200) NOT NULL,
    fecha_registro DATE NOT NULL,
    participantes INT NOT NULL,
    duracion_horas INT NOT NULL,
    CONSTRAINT pk_actividad_mesa PRIMARY KEY (codigo),
    CONSTRAINT fk_actividad_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_actividad(id_tipo),
    CONSTRAINT fk_actividad_estado FOREIGN KEY (id_estado) REFERENCES estado_actividad(id_estado),
    CONSTRAINT fk_actividad_grupo FOREIGN KEY (id_grupo) REFERENCES grupo_solicitante(id)
);

-- 5. Subtipo Torneo
CREATE TABLE torneo (
    codigo_actividad VARCHAR(8) NOT NULL,
    rondas INT NOT NULL,
    formato VARCHAR(30) NOT NULL,
    CONSTRAINT pk_torneo PRIMARY KEY (codigo_actividad),
    CONSTRAINT fk_torneo_actividad FOREIGN KEY (codigo_actividad) REFERENCES actividad_mesa(codigo) ON DELETE CASCADE
);

-- 6. Subtipo Taller
CREATE TABLE taller (
    codigo_actividad VARCHAR(8) NOT NULL,
    nivel VARCHAR(30) NOT NULL,
    materiales VARCHAR(40) NOT NULL,
    CONSTRAINT pk_taller PRIMARY KEY (codigo_actividad),
    CONSTRAINT fk_taller_actividad FOREIGN KEY (codigo_actividad) REFERENCES actividad_mesa(codigo) ON DELETE CASCADE
);

-- Datos iniciales obligatorios
INSERT INTO tipo_actividad (nombre) VALUES ('Torneo'), ('Taller');

INSERT INTO estado_actividad (nombre, orden) VALUES
    ('Registrado', 1),
    ('En proceso', 2),
    ('Listo', 3),
    ('Cerrado', 4);

-- Datos ficticios iniciales de prueba (C8)
INSERT INTO grupo_solicitante (codigo, nombre) VALUES
    ('GRP-01', 'Club Meeple Ñuñoa'),
    ('GRP-02', 'Asociación Dados del Sur');