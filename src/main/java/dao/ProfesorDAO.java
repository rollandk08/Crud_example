package dao;
import java.sql.*;
import java.util.*;
import model.Profesor;
import utils.Validation;
/** Conserva la relación profesor-persona; las escrituras son atómicas. */
public class ProfesorDAO {
 private static final String SELECT = "SELECT p.*, t.id_profesor, t.especialidad, t.sueldo FROM profesor t JOIN persona p ON p.id_persona=t.id_persona";
 private Profesor map(ResultSet rs) throws SQLException {
  Profesor a = new Profesor(); a.setId_Profesor(rs.getInt("id_profesor")); a.setId_Persona(rs.getInt("id_persona"));
  a.setNombre(rs.getString("nombre")); a.setApellido(rs.getString("apellido")); a.setEdad(rs.getInt("edad"));
  a.setDni(rs.getString("dni")); a.setCorreo(rs.getString("correo"));
  a.setEspecialidad(rs.getString("especialidad")); a.setSueldo(rs.getBigDecimal("sueldo")); return a;
 }
 public List<Profesor> listar() { return Jdbc.read(c -> Jdbc.query(c, SELECT + " ORDER BY t.id_profesor", this::map)); }
 public Profesor buscarPorId(int id) { return Jdbc.read(c -> Jdbc.one(c, SELECT + " WHERE t.id_profesor=?", this::map, id)); }
 public void registrar(Profesor a) {
  Validation.profesor(a);
  Jdbc.transaction(c -> {
   int person = Jdbc.insert(c, "INSERT INTO persona(nombre,apellido,edad,dni,correo) VALUES(?,?,?,?,?)", a.getNombre(),a.getApellido(),a.getEdad(),a.getDni(),a.getCorreo());
   int id = Jdbc.insert(c, "INSERT INTO profesor(id_persona,especialidad,sueldo) VALUES(?,?,?)", person,a.getEspecialidad(),a.getSueldo());
   a.setId_Persona(person); a.setId_Profesor(id); return null;
  });
 }
 public void actualizar(Profesor a) {
  Validation.profesor(a);
  Jdbc.transaction(c -> {
   // El id_persona se resuelve en BD: no se confía en el campo oculto del navegador.
   Integer person = Jdbc.one(c, "SELECT id_persona FROM profesor WHERE id_profesor=? FOR UPDATE", rs -> rs.getInt(1), a.getId_Profesor());
   if (person == null) throw new NoSuchElementException();
   Jdbc.update(c, "UPDATE persona SET nombre=?,apellido=?,edad=?,dni=?,correo=? WHERE id_persona=?", a.getNombre(),a.getApellido(),a.getEdad(),a.getDni(),a.getCorreo(),person);
   Jdbc.update(c, "UPDATE profesor SET especialidad=?,sueldo=? WHERE id_profesor=?", a.getEspecialidad(),a.getSueldo(),a.getId_Profesor());
   a.setId_Persona(person); return null;
  });
 }
 public void eliminar(int id) {
  Jdbc.transaction(c -> {
   Integer person = Jdbc.one(c,"SELECT id_persona FROM profesor WHERE id_profesor=? FOR UPDATE", rs -> rs.getInt(1),id);
   if (person == null) throw new NoSuchElementException();
   Jdbc.requireOne(Jdbc.update(c,"DELETE FROM profesor WHERE id_profesor=?",id));
   // Una persona puede ser alumno y profesor: no borrar el otro vínculo.
   Jdbc.update(c,"DELETE FROM persona WHERE id_persona=? AND NOT EXISTS (SELECT 1 FROM alumno WHERE id_persona=?) AND NOT EXISTS (SELECT 1 FROM profesor WHERE id_persona=?)",person,person,person);
   return null;
  });
 }
}
