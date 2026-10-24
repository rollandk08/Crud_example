package integration;
import java.io.*;
import java.sql.*;
import java.nio.charset.StandardCharsets;
import model.*;
import dao.*;
public final class TestDatabase {
 public static void reset() throws Exception {
  // No se permite que las pruebas destructivas apunten a MySQL ni a la BD del usuario.
  if(!utils.ConfigReader.get("db.url").startsWith("jdbc:h2:mem:"))throw new IllegalStateException("Las pruebas requieren H2 en memoria");
  try(Connection c=Conexion.getConexion();Reader reader=new InputStreamReader(TestDatabase.class.getResourceAsStream("/schema.sql"),StandardCharsets.UTF_8)){org.h2.tools.RunScript.execute(c,reader);}
 }
 public static Alumno alumno(String code,String dni){Alumno a=new Alumno("Ana","Demo",20,dni,"ana@example.test",code,"Sistemas");new AlumnoDAO().registrar(a);return a;}
 public static Profesor profesor(){Profesor p=new Profesor("Luis","Docente",35,"99100000","luis@example.test","Java",new java.math.BigDecimal("2500.00"));new ProfesorDAO().registrar(p);return p;}
 public static Curso curso(Profesor p){Curso c=new Curso(p.getId_Profesor(),"DevOps",3);new CursoDAO().registrar(c);return c;}
 public static Matricula matricula(Alumno a,Curso c){Matricula m=new Matricula();m.setIdAlumno(a.getId_Alumno());m.setIdCurso(c.getId_Curso());m.setPeriodo("2026-2");m.setEstado("ACTIVA");new MatriculaDAO().registrar(m);return m;}
 public static int count(String table){if(!java.util.Set.of("persona","alumno","profesor","curso","usuario","matricula").contains(table))throw new IllegalArgumentException();return Jdbc.read(c->Jdbc.one(c,"SELECT COUNT(*) FROM "+table,rs->rs.getInt(1)));}
}
