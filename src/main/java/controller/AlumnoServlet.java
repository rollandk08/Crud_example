package controller;
import java.util.List;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import model.Alumno;
import dao.AlumnoDAO;
import utils.Validation;
@WebServlet("/alumnos")
public class AlumnoServlet extends CrudServlet<Alumno> {
 private final AlumnoDAO dao=new AlumnoDAO();
 protected String module(){return "alumnos";} protected String entity(){return "alumno";} protected String listName(){return "listaAlumnos";}
 protected List<Alumno> list(){return dao.listar();} protected Alumno find(int id){return dao.buscarPorId(id);}
 protected int id(Alumno a){return a.getId_Alumno();} protected void create(Alumno a){dao.registrar(a);} protected void update(Alumno a){dao.actualizar(a);} protected void delete(int id){dao.eliminar(id);}
 protected Alumno parse(HttpServletRequest req){Alumno a=new Alumno();person(req,a);a.setId_Alumno(Validation.optionalId(req.getParameter("id_alumno")));a.setCodigoAlumno(req.getParameter("cod_alumno"));a.setCarrera(req.getParameter("carrera"));return a;}
 
}
