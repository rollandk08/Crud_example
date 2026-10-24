package dao;
import java.sql.*;
import java.util.*;
import model.Matricula;
import utils.Validation;
public class MatriculaDAO {
 private static final String SELECT="SELECT m.*,p.nombre,p.apellido,c.nombre_curso FROM matricula m JOIN alumno a ON a.id_alumno=m.id_alumno JOIN persona p ON p.id_persona=a.id_persona JOIN curso c ON c.id_curso=m.id_curso";
 private Matricula map(ResultSet rs) throws SQLException {
  Matricula m=new Matricula(); m.setIdMatricula(rs.getInt("id_matricula")); m.setIdAlumno(rs.getInt("id_alumno")); m.setIdCurso(rs.getInt("id_curso"));
  m.setPeriodo(rs.getString("periodo")); m.setEstado(rs.getString("estado")); m.setAlumno(rs.getString("nombre")+" "+rs.getString("apellido")); m.setCurso(rs.getString("nombre_curso")); return m;
 }
 public List<Matricula> listar(){ return Jdbc.read(c -> Jdbc.query(c,SELECT+" ORDER BY m.id_matricula",this::map)); }
 public Matricula buscarPorId(int id){ return Jdbc.read(c -> Jdbc.one(c,SELECT+" WHERE m.id_matricula=?",this::map,id)); }
 public void registrar(Matricula m){ Validation.matricula(m); int id=Jdbc.transaction(c -> Jdbc.insert(c,"INSERT INTO matricula(id_alumno,id_curso,periodo,estado) VALUES(?,?,?,?)",m.getIdAlumno(),m.getIdCurso(),m.getPeriodo(),m.getEstado())); m.setIdMatricula(id); }
 public void actualizar(Matricula m){
  Validation.matricula(m); Jdbc.transaction(c -> {
   if(Jdbc.one(c,"SELECT id_matricula FROM matricula WHERE id_matricula=? FOR UPDATE",rs -> rs.getInt(1),m.getIdMatricula()) == null) throw new NoSuchElementException();
   Jdbc.update(c,"UPDATE matricula SET id_alumno=?,id_curso=?,periodo=?,estado=? WHERE id_matricula=?",m.getIdAlumno(),m.getIdCurso(),m.getPeriodo(),m.getEstado(),m.getIdMatricula()); return null;
  });
 }
 public void eliminar(int id){ Jdbc.transaction(c -> { Jdbc.requireOne(Jdbc.update(c,"DELETE FROM matricula WHERE id_matricula=?",id)); return null; }); }
}
