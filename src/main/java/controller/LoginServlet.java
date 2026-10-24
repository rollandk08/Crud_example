package controller;
import java.io.IOException;
import javax.servlet.*;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import dao.UsuarioDAO;
import model.Usuario;
import security.*;
@WebServlet("/login")
public class LoginServlet extends HttpServlet {
 private final UsuarioDAO users=new UsuarioDAO(); private final LoginThrottle throttle=new LoginThrottle();
 protected void doGet(HttpServletRequest req,HttpServletResponse res) throws ServletException,IOException {
  if(req.getSession().getAttribute("usuarioLogueado")!=null){res.sendRedirect(req.getContextPath()+"/");return;}
  Csrf.token(req.getSession()); req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req,res);
 }
 protected void doPost(HttpServletRequest req,HttpServletResponse res) throws ServletException,IOException {
  if(!throttle.acquire(req.getRemoteAddr())){res.setHeader("Retry-After","300");res.sendError(429);return;}
  String name=req.getParameter("username"),password=req.getParameter("password");
  Usuario user=users.login(name==null || name.length()>50?"":name.trim(),password);
  if(user==null){res.setStatus(401);req.setAttribute("error","Usuario o contraseña incorrectos.");req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req,res);return;}
  throttle.success(req.getRemoteAddr());
  HttpSession previous=req.getSession(false); if(previous!=null)previous.invalidate();
  HttpSession session=req.getSession(true); session.setMaxInactiveInterval(900); session.setAttribute("usuarioLogueado",user); Csrf.token(session);
  res.sendRedirect(req.getContextPath()+"/");
 }
}
