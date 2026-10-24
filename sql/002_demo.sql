-- Opcional, reejecutable, no sobrescribe filas existentes. Ejecutar con -D colegio.
START TRANSACTION;
INSERT INTO persona(nombre,apellido,edad,dni,correo)
SELECT 'Ana','Demo',20,'99000001','ana.demo@example.test' WHERE NOT EXISTS(SELECT 1 FROM persona WHERE dni='99000001');
INSERT INTO persona(nombre,apellido,edad,dni,correo)
SELECT 'Luis','Docente Demo',35,'99000002','luis.demo@example.test' WHERE NOT EXISTS(SELECT 1 FROM persona WHERE dni='99000002');
INSERT INTO alumno(id_persona,cod_alumno,carrera)
SELECT p.id_persona,'DEMO-ISAM-01','Desarrollo de Sistemas' FROM persona p WHERE dni='99000001'
AND NOT EXISTS(SELECT 1 FROM alumno WHERE cod_alumno='DEMO-ISAM-01');
INSERT INTO profesor(id_persona,especialidad,sueldo)
SELECT p.id_persona,'DevOps ISAM DEMO',2500.00 FROM persona p WHERE dni='99000002'
AND NOT EXISTS(SELECT 1 FROM profesor WHERE id_persona=p.id_persona);
INSERT INTO curso(id_profesor,nombre_curso,creditos)
SELECT pr.id_profesor,'DevOps ISAM DEMO',3 FROM profesor pr JOIN persona p ON p.id_persona=pr.id_persona WHERE p.dni='99000002'
AND NOT EXISTS(SELECT 1 FROM curso WHERE nombre_curso='DevOps ISAM DEMO');
INSERT INTO matricula(id_alumno,id_curso,periodo,estado)
SELECT a.id_alumno,c.id_curso,'2026-2','ACTIVA' FROM alumno a CROSS JOIN curso c WHERE a.cod_alumno='DEMO-ISAM-01' AND c.nombre_curso='DevOps ISAM DEMO'
AND NOT EXISTS(SELECT 1 FROM matricula m WHERE m.id_alumno=a.id_alumno AND m.id_curso=c.id_curso AND m.periodo='2026-2');
COMMIT;
-- Usuarios demo: herramienta Java con DEMO_PASSWORD externo; nunca claves en texto plano en SQL.
