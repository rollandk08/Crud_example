package controller;
import java.io.IOException;
import java.util.*;
import javax.servlet.*;
import javax.servlet.http.*;
import utils.Validation;
import dao.DataAccessException;
/** Flujo MVC común: lectura GET, escritura POST, validación y Post/Redirect/Get. */
public abstract class CrudServlet<T> extends HttpServlet {
 protected abstract String module(); protected abstract String entity(); protected abstract String listName();
 protected abstract List<T> list(); protected abstract T find(int id); protected abstract T parse(HttpServletRequest req);
 protected abstract int id(T value); protected abstract void create(T value); protected abstract void update(T value); protected abstract void delete(int id);
 protected void options(HttpServletRequest req) { }
 protected void doGet(HttpServletRequest req,HttpServletResponse res) throws ServletException,IOException {
  String action=req.getParameter("accion"); if(action==null)action="listar";
  try {
   switch(action){
    case "listar":
     req.setAttribute(listName(),list());
     HttpSession session=req.getSession(false);
     if(session!=null){req.setAttribute("mensaje",session.getAttribute("flash"));session.removeAttribute("flash");}
     req.getRequestDispatcher("/WEB-INF/views/"+module()+"/listar.jsp").forward(req,res);break;
    case "nuevo": options(req);form(req,res);break;
    case "editar":
     T value=find(Validation.id(req.getParameter("id"))); if(value==null){res.sendError(404);return;}
     req.setAttribute(entity(),value);options(req);form(req,res);break;
    case "eliminar":res.setHeader("Allow","POST");res.sendError(405);break;
    default:res.sendError(400);
   }
  } catch(IllegalArgumentException e){res.sendError(400);}
 }
 protected void doPost(HttpServletRequest req,HttpServletResponse res) throws ServletException,IOException {
  String action=req.getParameter("accion"); if(action==null)action="guardar";
  if(!Set.of("guardar","eliminar").contains(action)){res.sendError(400);return;}
  if("eliminar".equals(action)){
   try {delete(Validation.id(req.getParameter("id")));success(req,res,"Registro eliminado.");}
   catch(IllegalArgumentException e){res.sendError(400);} return;
  }
  try {
   T value=parse(req);req.setAttribute(entity(),value);
   if(id(value)==0)create(value);else update(value);
   success(req,res,"Registro guardado correctamente.");
  } catch(IllegalArgumentException e){res.setStatus(400);req.setAttribute("error",e.getMessage());options(req);form(req,res);}
  catch(DataAccessException e){
   if(!e.isConflict())throw e;
   res.setStatus(409);req.setAttribute("error","Datos duplicados o referencia inexistente. Revise los campos.");options(req);form(req,res);
  }
 }
 private void form(HttpServletRequest req,HttpServletResponse res) throws ServletException,IOException {req.getRequestDispatcher("/WEB-INF/views/"+module()+"/formulario.jsp").forward(req,res);}
 private void success(HttpServletRequest req,HttpServletResponse res,String message) throws IOException {
  req.getSession().setAttribute("flash",message);res.sendRedirect(req.getContextPath()+"/"+module());
 }
 protected void person(HttpServletRequest req,model.Persona p){
  p.setNombre(req.getParameter("nombre"));p.setApellido(req.getParameter("apellido"));p.setEdad(Validation.integer(req.getParameter("edad"),"Edad",1,120));
  p.setDni(req.getParameter("dni"));p.setCorreo(req.getParameter("correo"));
 }
}
