package controller;
import java.util.List;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import model.Curso;
import dao.CursoDAO;
import utils.Validation;
@WebServlet("/cursos")
public class CursoServlet extends CrudServlet<Curso> {
 private final CursoDAO dao=new CursoDAO();
 protected String module(){return "cursos";} protected String entity(){return "curso";} protected String listName(){return "listaCursos";}
 protected List<Curso> list(){return dao.listar();} protected Curso find(int id){return dao.buscarPorId(id);}
 protected int id(Curso a){return a.getId_Curso();} protected void create(Curso a){dao.registrar(a);} protected void update(Curso a){dao.actualizar(a);} protected void delete(int id){dao.eliminar(id);}
 protected Curso parse(HttpServletRequest req){Curso a=new Curso();a.setId_Curso(Validation.optionalId(req.getParameter("id_curso")));a.setId_Profesor(Validation.id(req.getParameter("id_profesor")));a.setNombre_Curso(req.getParameter("nombre_curso"));a.setCreditos(Validation.integer(req.getParameter("creditos"),"Créditos",1,30));return a;}
 protected void options(HttpServletRequest req){req.setAttribute("listaProfesores",new dao.ProfesorDAO().listar());}
}
