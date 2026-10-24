package integration;
import dao.*;
import model.*;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
class CrudDAOIT {
 @BeforeEach void setup() throws Exception {TestDatabase.reset();}
 @Test void alumnoCrudAndPersonIdCannotBeForged(){
  Alumno a=TestDatabase.alumno("A-1","99000001"), other=TestDatabase.alumno("A-2","99000002");
  AlumnoDAO dao=new AlumnoDAO();assertEquals(2,dao.listar().size());
  a.setId_Persona(other.getId_Persona());a.setNombre("Editada");dao.actualizar(a);
  assertEquals("Editada",dao.buscarPorId(a.getId_Alumno()).getNombre());assertEquals("Ana",dao.buscarPorId(other.getId_Alumno()).getNombre());
  dao.eliminar(a.getId_Alumno());assertNull(dao.buscarPorId(a.getId_Alumno()));assertEquals(1,TestDatabase.count("persona"));
 }
 @Test void rollbackPreventsOrphanPersonOnDuplicateCode(){
  TestDatabase.alumno("DUP","99000001");assertThrows(DataAccessException.class,()->TestDatabase.alumno("DUP","99000002"));
  assertEquals(1,TestDatabase.count("persona"));assertEquals(1,TestDatabase.count("alumno"));
 }
 @Test void updateRollbackPreservesBothTables(){
  Alumno a=TestDatabase.alumno("A-1","99000001");TestDatabase.alumno("A-2","99000002");a.setNombre("No persistir");a.setCodigoAlumno("A-2");
  assertThrows(DataAccessException.class,()->new AlumnoDAO().actualizar(a));assertEquals("Ana",new AlumnoDAO().buscarPorId(a.getId_Alumno()).getNombre());
 }
 @Test void professorCourseEnrollmentLifecycleAndReferences(){
  Profesor p=TestDatabase.profesor();p.setEspecialidad("DevOps");new ProfesorDAO().actualizar(p);assertEquals("DevOps",new ProfesorDAO().buscarPorId(p.getId_Profesor()).getEspecialidad());
  Curso c=TestDatabase.curso(p);c.setCreditos(4);new CursoDAO().actualizar(c);assertEquals(4,new CursoDAO().buscarPorId(c.getId_Curso()).getCreditos());
  Alumno a=TestDatabase.alumno("A-1","99000001");Matricula m=TestDatabase.matricula(a,c);assertEquals(1,new MatriculaDAO().listar().size());
  assertThrows(DataAccessException.class,()->TestDatabase.matricula(a,c));assertEquals(1,TestDatabase.count("matricula"));
  assertThrows(DataAccessException.class,()->new AlumnoDAO().eliminar(a.getId_Alumno()));assertNotNull(new AlumnoDAO().buscarPorId(a.getId_Alumno()));
  assertThrows(DataAccessException.class,()->new CursoDAO().eliminar(c.getId_Curso()));assertThrows(DataAccessException.class,()->new ProfesorDAO().eliminar(p.getId_Profesor()));
  m.setEstado("FINALIZADA");new MatriculaDAO().actualizar(m);assertEquals("FINALIZADA",new MatriculaDAO().buscarPorId(m.getIdMatricula()).getEstado());
  new MatriculaDAO().eliminar(m.getIdMatricula());new CursoDAO().eliminar(c.getId_Curso());new ProfesorDAO().eliminar(p.getId_Profesor());new AlumnoDAO().eliminar(a.getId_Alumno());assertEquals(0,TestDatabase.count("persona"));
 }
 @Test void missingForeignKeyIsRejected(){assertThrows(DataAccessException.class,()->new CursoDAO().registrar(new Curso(999,"Java",3)));assertEquals(0,TestDatabase.count("curso"));}
 @Test void deletePreservesPersonWithAnotherRole(){
  Alumno a=TestDatabase.alumno("A-1","99000001");Jdbc.transaction(c->{Jdbc.insert(c,"INSERT INTO profesor(id_persona,especialidad,sueldo) VALUES(?,?,?)",a.getId_Persona(),"Java",1000);return null;});
  new AlumnoDAO().eliminar(a.getId_Alumno());assertEquals(1,TestDatabase.count("persona"));assertEquals(1,new ProfesorDAO().listar().size());
 }
}
