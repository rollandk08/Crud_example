package controller;
import java.util.List;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import model.Profesor;
import dao.ProfesorDAO;
import utils.Validation;
@WebServlet("/profesores")
public class ProfesorServlet extends CrudServlet<Profesor> {
 private final ProfesorDAO dao=new ProfesorDAO();
 protected String module(){return "profesores";} protected String entity(){return "profesor";} protected String listName(){return "listaProfesores";}
 protected List<Profesor> list(){return dao.listar();} protected Profesor find(int id){return dao.buscarPorId(id);}
 protected int id(Profesor a){return a.getId_Profesor();} protected void create(Profesor a){dao.registrar(a);} protected void update(Profesor a){dao.actualizar(a);} protected void delete(int id){dao.eliminar(id);}
 protected Profesor parse(HttpServletRequest req){Profesor a=new Profesor();person(req,a);a.setId_Profesor(Validation.optionalId(req.getParameter("id_profesor")));a.setEspecialidad(req.getParameter("especialidad"));a.setSueldo(Validation.money(req.getParameter("sueldo")));return a;}
 
}
