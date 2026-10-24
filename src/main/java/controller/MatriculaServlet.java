package controller;
import java.util.List;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import model.Matricula;
import dao.MatriculaDAO;
import utils.Validation;
@WebServlet("/matriculas")
public class MatriculaServlet extends CrudServlet<Matricula> {
 private final MatriculaDAO dao=new MatriculaDAO();
 protected String module(){return "matriculas";} protected String entity(){return "matricula";} protected String listName(){return "listaMatriculas";}
 protected List<Matricula> list(){return dao.listar();} protected Matricula find(int id){return dao.buscarPorId(id);}
 protected int id(Matricula a){return a.getIdMatricula();} protected void create(Matricula a){dao.registrar(a);} protected void update(Matricula a){dao.actualizar(a);} protected void delete(int id){dao.eliminar(id);}
 protected Matricula parse(HttpServletRequest req){Matricula a=new Matricula();a.setIdMatricula(Validation.optionalId(req.getParameter("id_matricula")));a.setIdAlumno(Validation.id(req.getParameter("id_alumno")));a.setIdCurso(Validation.id(req.getParameter("id_curso")));a.setPeriodo(req.getParameter("periodo"));a.setEstado(req.getParameter("estado"));return a;}
 protected void options(HttpServletRequest req){req.setAttribute("listaAlumnos",new dao.AlumnoDAO().listar());req.setAttribute("listaCursos",new dao.CursoDAO().listar());}
}
