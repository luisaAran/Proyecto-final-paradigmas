DROP DATABASE IF EXISTS sistema_experto;
CREATE DATABASE sistema_experto CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE sistema_experto;

CREATE TABLE categorias (
		id INT AUTO_INCREMENT PRIMARY KEY,
		nombre VARCHAR(50) NOT NULL UNIQUE
);

CREATE TABLE enfermedades (
		id INT AUTO_INCREMENT PRIMARY KEY,
		nombre VARCHAR(80) NOT NULL UNIQUE,
		categoria_id INT NOT NULL,
		FOREIGN KEY (categoria_id) REFERENCES categorias(id)
);

CREATE TABLE sintomas (
		id INT AUTO_INCREMENT PRIMARY KEY,
		nombre VARCHAR(80) NOT NULL UNIQUE
);

CREATE TABLE recomendaciones (
		id INT AUTO_INCREMENT PRIMARY KEY,
		descripcion VARCHAR(120) NOT NULL UNIQUE
);

CREATE TABLE pacientes (
	id INT AUTO_INCREMENT PRIMARY KEY,
	nombre VARCHAR(80) NOT NULL,
	edad INT NOT NULL,
	UNIQUE KEY uq_paciente_nombre_edad (nombre, edad)
);

CREATE TABLE diagnosticos (
	id INT AUTO_INCREMENT PRIMARY KEY,
	paciente_id INT NOT NULL,
	fecha TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
	FOREIGN KEY (paciente_id) REFERENCES pacientes(id)
);

CREATE TABLE enfermedad_sintoma (
		enfermedad_id INT NOT NULL,
		sintoma_id INT NOT NULL,
		PRIMARY KEY (enfermedad_id, sintoma_id),
		FOREIGN KEY (enfermedad_id) REFERENCES enfermedades(id) ON DELETE CASCADE,
		FOREIGN KEY (sintoma_id) REFERENCES sintomas(id) ON DELETE CASCADE
);

CREATE TABLE enfermedad_recomendacion (
		enfermedad_id INT NOT NULL,
		recomendacion_id INT NOT NULL,
		PRIMARY KEY (enfermedad_id, recomendacion_id),
		FOREIGN KEY (enfermedad_id) REFERENCES enfermedades(id) ON DELETE CASCADE,
		FOREIGN KEY (recomendacion_id) REFERENCES recomendaciones(id) ON DELETE CASCADE
);

CREATE TABLE diagnostico_enfermedad (
	diagnostico_id INT NOT NULL,
	enfermedad_id INT NOT NULL,
	PRIMARY KEY (diagnostico_id, enfermedad_id),
	FOREIGN KEY (diagnostico_id) REFERENCES diagnosticos(id) ON DELETE CASCADE,
	FOREIGN KEY (enfermedad_id) REFERENCES enfermedades(id) ON DELETE CASCADE
);

CREATE TABLE diagnostico_sintoma (
	diagnostico_id INT NOT NULL,
	sintoma_id INT NOT NULL,
	PRIMARY KEY (diagnostico_id, sintoma_id),
	FOREIGN KEY (diagnostico_id) REFERENCES diagnosticos(id) ON DELETE CASCADE,
	FOREIGN KEY (sintoma_id) REFERENCES sintomas(id) ON DELETE CASCADE
);

-- Datos base
INSERT INTO categorias (nombre) VALUES
	('viral'),
	('digestiva'),
	('cronica');

INSERT INTO enfermedades (nombre, categoria_id) VALUES
	('gripa', 1),
	('covid19', 1),
	('gastritis', 2),
	('diabetes', 3),
	('hipertension', 3);

INSERT INTO sintomas (nombre) VALUES
	('fiebre'),
	('tos'),
	('dolor_cabeza'),
	('dolor_muscular'),
	('dificultad_respirar'),
	('perdida_olfato'),
	('perdida_gusto'),
	('dolor_abdominal'),
	('acidez'),
	('nausea'),
	('vomito'),
	('sed_excesiva'),
	('hambre_constante'),
	('perdida_peso'),
	('fatiga'),
	('mareo'),
	('vision_borrosa'),
	('palpitaciones');

INSERT INTO recomendaciones (descripcion) VALUES
	('descansar'),
	('hidratar'),
	('consultar_medico'),
	('aislamiento'),
	('dieta_blanda'),
	('antiacidos'),
	('control_glucosa'),
	('dieta_equilibrada'),
	('actividad_fisica'),
	('reducir_sal'),
	('ejercicio_moderado'),
	('controlar_peso');

-- Mapeo enfermedad-sintoma
INSERT INTO enfermedad_sintoma (enfermedad_id, sintoma_id) VALUES
	(1, 1), (1, 2), (1, 3), (1, 4),
	(2, 1), (2, 2), (2, 5), (2, 6), (2, 7),
	(3, 8), (3, 9), (3, 10), (3, 11),
	(4, 12), (4, 13), (4, 14), (4, 15),
	(5, 3), (5, 16), (5, 17), (5, 18);

-- Mapeo enfermedad-recomendacion
INSERT INTO enfermedad_recomendacion (enfermedad_id, recomendacion_id) VALUES
	(1, 1), (1, 2), (1, 3),
	(2, 2), (2, 3), (2, 4),
	(3, 3), (3, 5), (3, 6),
	(4, 3), (4, 7), (4, 8), (4, 9),
	(5, 3), (5, 10), (5, 11), (5, 12);

-- Consultas básicas
-- Listar categorías
SELECT * FROM categorias;

-- Listar enfermedades con categoría
SELECT e.id, e.nombre, c.nombre AS categoria
FROM enfermedades e
JOIN categorias c ON c.id = e.categoria_id;

-- Listar síntomas
SELECT * FROM sintomas;

-- Listar recomendaciones
SELECT * FROM recomendaciones;

-- Listar pacientes
SELECT * FROM pacientes;

-- Listar diagnósticos con paciente
SELECT d.id, p.nombre, p.edad, d.fecha
FROM diagnosticos d
JOIN pacientes p ON p.id = d.paciente_id;

-- Listar relaciones enfermedad-síntoma
SELECT es.enfermedad_id, e.nombre AS enfermedad, es.sintoma_id, s.nombre AS sintoma
FROM enfermedad_sintoma es
JOIN enfermedades e ON e.id = es.enfermedad_id
JOIN sintomas s ON s.id = es.sintoma_id;

-- Listar relaciones enfermedad-recomendación
SELECT er.enfermedad_id, e.nombre AS enfermedad, er.recomendacion_id, r.descripcion AS recomendacion
FROM enfermedad_recomendacion er
JOIN enfermedades e ON e.id = er.enfermedad_id
JOIN recomendaciones r ON r.id = er.recomendacion_id;

-- Listar relaciones diagnostico-enfermedad
SELECT de.diagnostico_id, de.enfermedad_id, e.nombre AS enfermedad
FROM diagnostico_enfermedad de
JOIN enfermedades e ON e.id = de.enfermedad_id;

-- Listar relaciones diagnostico-síntoma
SELECT ds.diagnostico_id, ds.sintoma_id, s.nombre AS sintoma
FROM diagnostico_sintoma ds
JOIN sintomas s ON s.id = ds.sintoma_id;
