-- Instalación vacía: replica las cinco tablas encontradas en colegio (MariaDB 10.4).
-- No contiene DROP, TRUNCATE ni datos reales. Ejecutar V001 después.
CREATE DATABASE IF NOT EXISTS colegio CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE colegio;
CREATE TABLE IF NOT EXISTS persona (
 id_persona INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
 nombre VARCHAR(100), apellido VARCHAR(100), edad INT, dni VARCHAR(8), correo VARCHAR(100)
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS alumno (
 id_alumno INT NOT NULL AUTO_INCREMENT PRIMARY KEY, id_persona INT,
 cod_alumno VARCHAR(20), carrera VARCHAR(100),
 CONSTRAINT alumno_ibfk_1 FOREIGN KEY(id_persona) REFERENCES persona(id_persona)
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS profesor (
 id_profesor INT NOT NULL AUTO_INCREMENT PRIMARY KEY, id_persona INT,
 especialidad VARCHAR(100), sueldo DECIMAL(10,2),
 CONSTRAINT profesor_ibfk_1 FOREIGN KEY(id_persona) REFERENCES persona(id_persona)
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS curso (
 id_curso INT NOT NULL AUTO_INCREMENT PRIMARY KEY, id_profesor INT,
 nombre_curso VARCHAR(100), creditos INT,
 CONSTRAINT curso_ibfk_1 FOREIGN KEY(id_profesor) REFERENCES profesor(id_profesor)
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS usuario (
 id_usuario INT NOT NULL AUTO_INCREMENT PRIMARY KEY, username VARCHAR(50) NOT NULL,
 password VARCHAR(100) NOT NULL, rol VARCHAR(20) NOT NULL, UNIQUE KEY username(username)
) ENGINE=InnoDB;
