package security;
import java.security.*;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import javax.servlet.http.*;
public final class Csrf {
 private Csrf() { }
 public static String token(HttpSession session) {
  synchronized(session) {
   String token=(String)session.getAttribute("csrfToken");
   if(token==null){byte[] bytes=new byte[32]; new SecureRandom().nextBytes(bytes); token=Base64.getUrlEncoder().withoutPadding().encodeToString(bytes); session.setAttribute("csrfToken",token);}
   return token;
  }
 }
 public static boolean valid(HttpServletRequest req) {
  HttpSession session=req.getSession(false); String supplied=req.getParameter("csrfToken");
  if(session==null || supplied==null || supplied.length()>128) return false;
  Object expected=session.getAttribute("csrfToken");
  return expected instanceof String s && MessageDigest.isEqual(s.getBytes(StandardCharsets.UTF_8),supplied.getBytes(StandardCharsets.UTF_8));
 }
}
