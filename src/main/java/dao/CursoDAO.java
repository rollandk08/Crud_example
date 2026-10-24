package dao;
import java.sql.*;
import java.util.*;
import model.Curso;
import utils.Validation;
public class CursoDAO {
 private static final String SELECT = "SELECT c.*,p.nombre,p.apellido FROM curso c JOIN profesor pr ON c.id_profesor=pr.id_profesor JOIN persona p ON p.id_persona=pr.id_persona";
 private Curso map(ResultSet rs) throws SQLException {
  Curso c=new Curso(); c.setId_Curso(rs.getInt("id_curso")); c.setId_Profesor(rs.getInt("id_profesor"));
  c.setNombre_Curso(rs.getString("nombre_curso")); c.setCreditos(rs.getInt("creditos"));
  c.setNombre_Profesor(rs.getString("nombre")); c.setApellido_Profesor(rs.getString("apellido")); return c;
 }
 public List<Curso> listar() { return Jdbc.read(c -> Jdbc.query(c,SELECT+" ORDER BY c.id_curso",this::map)); }
 public Curso buscarPorId(int id) { return Jdbc.read(c -> Jdbc.one(c,SELECT+" WHERE c.id_curso=?",this::map,id)); }
 public void registrar(Curso a) {
  Validation.curso(a); int id=Jdbc.transaction(c -> Jdbc.insert(c,"INSERT INTO curso(id_profesor,nombre_curso,creditos) VALUES(?,?,?)",a.getId_Profesor(),a.getNombre_Curso(),a.getCreditos())); a.setId_Curso(id);
 }
 public void actualizar(Curso a) {
  Validation.curso(a); Jdbc.transaction(c -> {
   if (Jdbc.one(c,"SELECT id_curso FROM curso WHERE id_curso=? FOR UPDATE",rs -> rs.getInt(1),a.getId_Curso()) == null) throw new NoSuchElementException();
   Jdbc.update(c,"UPDATE curso SET id_profesor=?,nombre_curso=?,creditos=? WHERE id_curso=?",a.getId_Profesor(),a.getNombre_Curso(),a.getCreditos(),a.getId_Curso()); return null;
  });
 }
 public void eliminar(int id) { Jdbc.transaction(c -> { Jdbc.requireOne(Jdbc.update(c,"DELETE FROM curso WHERE id_curso=?",id)); return null; }); }
}
