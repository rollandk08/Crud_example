package filter;
import java.io.IOException;
import java.util.Set;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import model.Usuario;
import security.AccessPolicy;
import security.Csrf;
/** Mapeado explícitamente en web.xml para controlar el orden. */
public class AuthFilter implements Filter {
 public void doFilter(ServletRequest request,ServletResponse response,FilterChain chain) throws IOException,ServletException {
  HttpServletRequest req=(HttpServletRequest)request; HttpServletResponse res=(HttpServletResponse)response;
  req.setCharacterEncoding("UTF-8"); res.setCharacterEncoding("UTF-8");
  res.setHeader("X-Content-Type-Options","nosniff"); res.setHeader("X-Frame-Options","DENY");
  res.setHeader("Referrer-Policy","same-origin"); res.setHeader("Cache-Control","no-store");
  res.setHeader("Content-Security-Policy","default-src 'none'; style-src 'self'; img-src 'self'; form-action 'self'; frame-ancestors 'none'; base-uri 'none'");
  if(req.isSecure()) res.setHeader("Strict-Transport-Security","max-age=31536000");
  String path=req.getServletPath(), method=req.getMethod(), action=req.getParameter("accion");
  if(action==null)action="listar";
  if(!Set.of("GET","HEAD","POST").contains(method)){res.sendError(405);return;}
  boolean publicPath=path.equals("/login") || path.startsWith("/assets/");
  HttpSession session=req.getSession(false);
  Usuario user=session==null?null:(Usuario)session.getAttribute("usuarioLogueado");
  if(!publicPath && user==null){res.sendRedirect(req.getContextPath()+"/login");return;}
  if((method.equals("GET") || method.equals("HEAD")) && (path.equals("/logout") || action.equals("eliminar"))){res.setHeader("Allow","POST");res.sendError(405);return;}
  if(!publicPath && !AccessPolicy.allowed(user.getRol(),method,action,path)){res.sendError(403);return;}
  if(method.equals("POST") && !Csrf.valid(req)){res.sendError(403);return;}
  if(!path.startsWith("/assets/")) Csrf.token(req.getSession());
  chain.doFilter(req,res);
 }

}
