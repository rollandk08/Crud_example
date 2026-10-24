package dao;
import java.sql.*;
import java.util.*;
import model.Alumno;
import utils.Validation;
/** Conserva la relación alumno-persona; las escrituras son atómicas. */
public class AlumnoDAO {
 private static final String SELECT = "SELECT p.*, t.id_alumno, t.cod_alumno, t.carrera FROM alumno t JOIN persona p ON p.id_persona=t.id_persona";
 private Alumno map(ResultSet rs) throws SQLException {
  Alumno a = new Alumno(); a.setId_Alumno(rs.getInt("id_alumno")); a.setId_Persona(rs.getInt("id_persona"));
  a.setNombre(rs.getString("nombre")); a.setApellido(rs.getString("apellido")); a.setEdad(rs.getInt("edad"));
  a.setDni(rs.getString("dni")); a.setCorreo(rs.getString("correo"));
  a.setCodigoAlumno(rs.getString("cod_alumno")); a.setCarrera(rs.getString("carrera")); return a;
 }
 public List<Alumno> listar() { return Jdbc.read(c -> Jdbc.query(c, SELECT + " ORDER BY t.id_alumno", this::map)); }
 public Alumno buscarPorId(int id) { return Jdbc.read(c -> Jdbc.one(c, SELECT + " WHERE t.id_alumno=?", this::map, id)); }
 public void registrar(Alumno a) {
  Validation.alumno(a);
  Jdbc.transaction(c -> {
   int person = Jdbc.insert(c, "INSERT INTO persona(nombre,apellido,edad,dni,correo) VALUES(?,?,?,?,?)", a.getNombre(),a.getApellido(),a.getEdad(),a.getDni(),a.getCorreo());
   int id = Jdbc.insert(c, "INSERT INTO alumno(id_persona,cod_alumno,carrera) VALUES(?,?,?)", person,a.getCodigoAlumno(),a.getCarrera());
   a.setId_Persona(person); a.setId_Alumno(id); return null;
  });
 }
 public void actualizar(Alumno a) {
  Validation.alumno(a);
  Jdbc.transaction(c -> {
   // El id_persona se resuelve en BD: no se confía en el campo oculto del navegador.
   Integer person = Jdbc.one(c, "SELECT id_persona FROM alumno WHERE id_alumno=? FOR UPDATE", rs -> rs.getInt(1), a.getId_Alumno());
   if (person == null) throw new NoSuchElementException();
   Jdbc.update(c, "UPDATE persona SET nombre=?,apellido=?,edad=?,dni=?,correo=? WHERE id_persona=?", a.getNombre(),a.getApellido(),a.getEdad(),a.getDni(),a.getCorreo(),person);
   Jdbc.update(c, "UPDATE alumno SET cod_alumno=?,carrera=? WHERE id_alumno=?", a.getCodigoAlumno(),a.getCarrera(),a.getId_Alumno());
   a.setId_Persona(person); return null;
  });
 }
 public void eliminar(int id) {
  Jdbc.transaction(c -> {
   Integer person = Jdbc.one(c,"SELECT id_persona FROM alumno WHERE id_alumno=? FOR UPDATE", rs -> rs.getInt(1),id);
   if (person == null) throw new NoSuchElementException();
   Jdbc.requireOne(Jdbc.update(c,"DELETE FROM alumno WHERE id_alumno=?",id));
   // Una persona puede ser alumno y profesor: no borrar el otro vínculo.
   Jdbc.update(c,"DELETE FROM persona WHERE id_persona=? AND NOT EXISTS (SELECT 1 FROM alumno WHERE id_persona=?) AND NOT EXISTS (SELECT 1 FROM profesor WHERE id_persona=?)",person,person,person);
   return null;
  });
 }
}
