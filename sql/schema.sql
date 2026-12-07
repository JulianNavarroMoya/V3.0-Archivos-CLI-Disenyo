-- Esquema de JobTrackr para PostgreSQL.
-- Nombres en minúsculas y sin comillas, para que coincidan con las entidades JPA.
-- Hibernate usa hbm2ddl.auto=validate: si algo no coincide, la aplicación no arranca.

CREATE TABLE empresa (
    id              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nombre          VARCHAR(120) NOT NULL UNIQUE,
    sector          VARCHAR(100),
    web             VARCHAR(255),
    fecha_registro  DATE NOT NULL
);

CREATE TABLE oferta (
    id                 BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    empresa_id         BIGINT NOT NULL REFERENCES empresa (id),
    titulo             VARCHAR(150) NOT NULL,
    descripcion        VARCHAR(2000),
    estado             VARCHAR(20) NOT NULL,
    fecha_postulacion  DATE NOT NULL,
    enlace             VARCHAR(500),
    salario            NUMERIC(10,2)
);

CREATE TABLE entrevista (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    oferta_id   BIGINT NOT NULL REFERENCES oferta (id) ON DELETE CASCADE,
    fecha       DATE NOT NULL,
    tipo        VARCHAR(20) NOT NULL,
    notas       VARCHAR(1000),
    resultado   VARCHAR(20) NOT NULL
);

CREATE TABLE contacto (
    id              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    empresa_id      BIGINT NOT NULL REFERENCES empresa (id),
    nombre          VARCHAR(120) NOT NULL,
    email           VARCHAR(150),
    telefono        VARCHAR(30),
    puesto          VARCHAR(120),
    fecha_contacto  DATE,
    notas           VARCHAR(1000)
);

CREATE TABLE nota (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    oferta_id   BIGINT NOT NULL REFERENCES oferta (id) ON DELETE CASCADE,
    contenido   VARCHAR(2000) NOT NULL,
    fecha       DATE NOT NULL
);
