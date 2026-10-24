-- Elegir la base en el cliente (-D colegio). Respaldo previo obligatorio.
-- Reejecutable. MySQL/MariaDB DDL hace commit implícito; cada paso es aditivo.
-- Si hay duplicados no se corrigen borrando: se detiene y se informa.
DELIMITER //
DROP PROCEDURE IF EXISTS isam_validar_migracion//
CREATE PROCEDURE isam_validar_migracion()
BEGIN
 IF EXISTS (SELECT dni FROM persona WHERE dni IS NOT NULL GROUP BY dni HAVING COUNT(*)>1) THEN
  SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT='DNI duplicados: revisar manualmente; no se elimina información';
 END IF;
 IF EXISTS (SELECT cod_alumno FROM alumno WHERE cod_alumno IS NOT NULL GROUP BY cod_alumno HAVING COUNT(*)>1) THEN
  SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT='Codigos duplicados: revisar manualmente; no se elimina información';
 END IF;
 IF NOT EXISTS (SELECT 1 FROM information_schema.statistics WHERE table_schema=DATABASE() AND table_name='persona' AND index_name='uq_persona_dni') THEN
  ALTER TABLE persona ADD UNIQUE KEY uq_persona_dni(dni);
 END IF;
 IF NOT EXISTS (SELECT 1 FROM information_schema.statistics WHERE table_schema=DATABASE() AND table_name='alumno' AND index_name='uq_alumno_codigo') THEN
  ALTER TABLE alumno ADD UNIQUE KEY uq_alumno_codigo(cod_alumno);
 END IF;
END//
CALL isam_validar_migracion()//
DROP PROCEDURE isam_validar_migracion//
DELIMITER ;
CREATE TABLE IF NOT EXISTS matricula (
 id_matricula INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
 id_alumno INT NOT NULL, id_curso INT NOT NULL,
 periodo VARCHAR(6) NOT NULL, estado VARCHAR(12) NOT NULL DEFAULT 'ACTIVA',
 creado_en TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
 CONSTRAINT fk_matricula_alumno FOREIGN KEY(id_alumno) REFERENCES alumno(id_alumno) ON DELETE RESTRICT,
 CONSTRAINT fk_matricula_curso FOREIGN KEY(id_curso) REFERENCES curso(id_curso) ON DELETE RESTRICT,
 UNIQUE KEY uq_matricula_periodo(id_alumno,id_curso,periodo),
 CONSTRAINT ck_matricula_estado CHECK(estado IN ('ACTIVA','ANULADA','FINALIZADA'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
-- Las claves se convierten con tools.DatabaseTool migrate-passwords; no SQL SHA/MD5.
