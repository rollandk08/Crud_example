package controller;
import java.io.IOException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
@WebServlet("/logout")
public class LogoutServlet extends HttpServlet {
 protected void doPost(HttpServletRequest req,HttpServletResponse res) throws IOException {
  HttpSession session=req.getSession(false); if(session!=null)session.invalidate();
  Cookie cookie=new Cookie("JSESSIONID",""); cookie.setMaxAge(0); cookie.setPath(req.getContextPath().isEmpty()?"/":req.getContextPath()); cookie.setHttpOnly(true); cookie.setSecure(req.isSecure());res.addCookie(cookie);
  res.sendRedirect(req.getContextPath()+"/login");
 }
 protected void doGet(HttpServletRequest req,HttpServletResponse res) throws IOException {res.setHeader("Allow","POST");res.sendError(405);}
}
