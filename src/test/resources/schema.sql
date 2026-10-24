DROP ALL OBJECTS;
CREATE TABLE persona(id_persona INT AUTO_INCREMENT PRIMARY KEY,nombre VARCHAR(100),apellido VARCHAR(100),edad INT,dni VARCHAR(8) UNIQUE,correo VARCHAR(100));
CREATE TABLE alumno(id_alumno INT AUTO_INCREMENT PRIMARY KEY,id_persona INT REFERENCES persona(id_persona),cod_alumno VARCHAR(20) UNIQUE,carrera VARCHAR(100));
CREATE TABLE profesor(id_profesor INT AUTO_INCREMENT PRIMARY KEY,id_persona INT REFERENCES persona(id_persona),especialidad VARCHAR(100),sueldo DECIMAL(10,2));
CREATE TABLE curso(id_curso INT AUTO_INCREMENT PRIMARY KEY,id_profesor INT REFERENCES profesor(id_profesor),nombre_curso VARCHAR(100),creditos INT);
CREATE TABLE usuario(id_usuario INT AUTO_INCREMENT PRIMARY KEY,username VARCHAR(50) NOT NULL UNIQUE,password VARCHAR(100) NOT NULL,rol VARCHAR(20) NOT NULL);
CREATE TABLE matricula(id_matricula INT AUTO_INCREMENT PRIMARY KEY,id_alumno INT NOT NULL REFERENCES alumno(id_alumno),id_curso INT NOT NULL REFERENCES curso(id_curso),periodo VARCHAR(6) NOT NULL,estado VARCHAR(12) NOT NULL,creado_en TIMESTAMP DEFAULT CURRENT_TIMESTAMP,UNIQUE(id_alumno,id_curso,periodo),CHECK(estado IN ('ACTIVA','ANULADA','FINALIZADA')));
