
DROP DATABASE IF EXISTS blackjack;
CREATE DATABASE blackjack CHARACTER SET utf8mb4;
USE blackjack;

CREATE TABLE jugador (
    id      INT AUTO_INCREMENT PRIMARY KEY,
    nombre  VARCHAR(16) NOT NULL UNIQUE
);

CREATE TABLE partida (
    id                INT AUTO_INCREMENT PRIMARY KEY,
    jugador_id        INT NOT NULL,
    fichas_iniciales  INT NOT NULL,
    limite_crupier    INT NOT NULL DEFAULT 17,
    fecha             TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (jugador_id) REFERENCES jugador(id)
);

CREATE TABLE ronda (
    id               INT AUTO_INCREMENT PRIMARY KEY,
    partida_id       INT NOT NULL,
    apuesta          INT NOT NULL,
    puntos_jugador   INT NOT NULL,
    puntos_crupier   INT NOT NULL,
    resultado        TINYINT NOT NULL,  
    cambio_fichas    INT NOT NULL,
    FOREIGN KEY (partida_id) REFERENCES partida(id)
);

CREATE TABLE habilidad (
    id      INT AUTO_INCREMENT PRIMARY KEY,
    nombre  VARCHAR(40) NOT NULL UNIQUE
);

CREATE TABLE partida_habilidad (
    partida_id    INT NOT NULL,
    habilidad_id  INT NOT NULL,
    PRIMARY KEY (partida_id, habilidad_id),
    FOREIGN KEY (partida_id)   REFERENCES partida(id),
    FOREIGN KEY (habilidad_id) REFERENCES habilidad(id)
);

INSERT INTO habilidad (nombre) VALUES
    ('Duplicar Puntos'), ('Bonus por Figura'), ('Seguro de Pasarse');

INSERT INTO jugador (nombre) VALUES ('Manin'), ('Ana'), ('Luis');

INSERT INTO partida (jugador_id, fichas_iniciales, limite_crupier) VALUES
    (1, 500, 17),
    (1, 1000, 18),
    (2, 500, 16),
    (3, 500, 17);

INSERT INTO partida_habilidad (partida_id, habilidad_id) VALUES
    (1, 1), (1, 3),
    (2, 2),
    (3, 1), (3, 2), (3, 3),
    (4, 3);

INSERT INTO ronda (partida_id, apuesta, puntos_jugador, puntos_crupier, resultado, cambio_fichas) VALUES
    (1, 50, 20, 18,  1,  100),
    (1, 50, 24, 19, -1,  -50),
    (1, 30, 18, 18,  0,    0),
    (2, 100, 21, 20, 1,  150),
    (2, 100, 17, 19, -1, -100),
    (3, 20, 19, 22,  1,   40),
    (3, 20, 15, 20, -1,  -20),
    (4, 50, 22, 17, -1,  -25);


SELECT * FROM jugador;

SELECT j.nombre, r.apuesta, r.puntos_jugador, r.puntos_crupier, r.resultado, r.cambio_fichas
FROM ronda r
JOIN partida p ON p.id = r.partida_id
JOIN jugador j ON j.id = p.jugador_id
ORDER BY r.id;

SELECT j.nombre,
       SUM(r.resultado = 1)  AS ganadas,
       SUM(r.resultado = -1) AS perdidas,
       SUM(r.resultado = 0)  AS empates
FROM jugador j
JOIN partida p ON p.jugador_id = j.id
JOIN ronda r   ON r.partida_id = p.id
GROUP BY j.id, j.nombre;

SELECT j.nombre, SUM(r.cambio_fichas) AS total_fichas
FROM jugador j
JOIN partida p ON p.jugador_id = j.id
JOIN ronda r   ON r.partida_id = p.id
GROUP BY j.id, j.nombre
ORDER BY total_fichas DESC;

SELECT h.nombre, COUNT(*) AS veces_elegida
FROM habilidad h
JOIN partida_habilidad ph ON ph.habilidad_id = h.id
GROUP BY h.id, h.nombre
ORDER BY veces_elegida DESC;

SELECT AVG(apuesta) AS promedio, MAX(apuesta) AS maxima FROM ronda;
