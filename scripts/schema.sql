BEGIN;

-- Tabla de usuarios
CREATE TABLE IF NOT EXISTS usuarios (
    id_usuario SERIAL PRIMARY KEY,
    nombre  VARCHAR(20) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- LOWER permite la insensibilidad a mayúsculas y minúsculas
CREATE UNIQUE INDEX IF NOT EXISTS usuarios_nombre_unico ON usuarios (LOWER(nombre));

-- Tabla de trivias
CREATE TABLE IF NOT EXISTS trivias (
    id_trivia SERIAL PRIMARY KEY,
    id_usuario INT NOT NULL,
    titulo VARCHAR(100) NOT NULL,
    tema VARCHAR(50) NOT NULL,
    descripcion TEXT,
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_usuario) REFERENCES usuarios(id_usuario)
);

-- Preguntas de cada trivia
CREATE TABLE IF NOT EXISTS preguntas (
    id_pregunta SERIAL PRIMARY KEY,
    id_trivia INT NOT NULL,
    pregunta TEXT NOT NULL,
    orden INT NOT NULL DEFAULT 0,
    tiempo_limite INT NOT NULL DEFAULT 20,
    puntos INT NOT NULL DEFAULT 100,
    FOREIGN KEY (id_trivia) REFERENCES trivias(id_trivia),
    CHECK (tiempo_limite > 0),
    CHECK (puntos >= 0)
);

-- Opciones de cada pregunta
CREATE TABLE IF NOT EXISTS opciones (
    id_opcion SERIAL PRIMARY KEY,
    id_pregunta INT NOT NULL,
    opcion VARCHAR(255) NOT NULL,
    es_correcta BOOLEAN NOT NULL DEFAULT FALSE,
    FOREIGN KEY (id_pregunta) REFERENCES preguntas(id_pregunta),
    UNIQUE (id_pregunta, id_opcion)
);

-- Evitar que una pregunta tenga varias respuestas correctas
CREATE UNIQUE INDEX IF NOT EXISTS una_opcion_correcta
ON opciones(id_pregunta)
WHERE es_correcta = TRUE;

-- Tabla de partidas
CREATE TABLE IF NOT EXISTS partidas (
    id_partida SERIAL PRIMARY KEY,
    id_trivia INT NOT NULL,
    id_anfitrion INT NOT NULL,
    codigo VARCHAR(6) NOT NULL UNIQUE,
    estado VARCHAR(20) NOT NULL DEFAULT 'ESPERA',
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    fecha_inicio TIMESTAMP,
    fecha_fin TIMESTAMP,
    FOREIGN KEY (id_trivia) REFERENCES trivias(id_trivia),
    FOREIGN KEY (id_anfitrion) REFERENCES usuarios(id_usuario),
    CHECK (estado IN ('ESPERA', 'EN_CURSO', 'FINALIZADA'))
);

-- Jugadores registrados en cada partida
CREATE TABLE IF NOT EXISTS participantes (
    id_participante SERIAL PRIMARY KEY,
    id_partida INT NOT NULL,
    id_usuario INT NOT NULL,
    puntaje INT NOT NULL DEFAULT 0,
    fecha_union TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_partida) REFERENCES partidas(id_partida),
    FOREIGN KEY (id_usuario) REFERENCES usuarios(id_usuario),
    UNIQUE (id_partida, id_usuario)
);

-- Respuestas de los jugadores
CREATE TABLE IF NOT EXISTS respuestas (
    id_respuesta SERIAL PRIMARY KEY,
    id_participante INT NOT NULL,
    id_pregunta INT NOT NULL,
    id_opcion INT NOT NULL,
    es_correcta BOOLEAN NOT NULL,
    tiempo_respuesta INT NOT NULL,
    puntos_obtenidos INT NOT NULL DEFAULT 0,
    fecha_respuesta TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_participante) REFERENCES participantes(id_participante),
    FOREIGN KEY (id_pregunta) REFERENCES preguntas(id_pregunta),
    FOREIGN KEY (id_pregunta, id_opcion) REFERENCES opciones(id_pregunta, id_opcion),
    UNIQUE (id_participante, id_pregunta),
    CHECK (tiempo_respuesta >= 0)
);

COMMIT;
