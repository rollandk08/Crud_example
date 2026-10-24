package filter;
import javax.servlet.*;
import javax.servlet.http.*;
import model.Usuario;
import org.junit.jupiter.api.*;
import static org.mockito.Mockito.*;
class AuthFilterTest {
 HttpServletRequest req;HttpServletResponse res;HttpSession session;FilterChain chain;
 @BeforeEach void setup(){req=mock(HttpServletRequest.class);res=mock(HttpServletResponse.class);session=mock(HttpSession.class);chain=mock(FilterChain.class);when(req.getServletPath()).thenReturn("/alumnos");when(req.getContextPath()).thenReturn("/CRUD");when(req.getMethod()).thenReturn("GET");when(req.getRemoteAddr()).thenReturn("127.0.0.1");}
 void user(String role){Usuario u=new Usuario();u.setRol(role);when(req.getSession(false)).thenReturn(session);when(req.getSession()).thenReturn(session);when(session.getAttribute("usuarioLogueado")).thenReturn(u);when(session.getAttribute("csrfToken")).thenReturn("token");}
 @Test void redirectsAnonymous() throws Exception {new AuthFilter().doFilter(req,res,chain);verify(res).sendRedirect("/CRUD/login");verifyNoInteractions(chain);}
 @Test void deniesConsultaPost() throws Exception {user("CONSULTA");when(req.getMethod()).thenReturn("POST");new AuthFilter().doFilter(req,res,chain);verify(res).sendError(403);verifyNoInteractions(chain);}
 @Test void deniesOperatorDelete() throws Exception {user("OPERADOR");when(req.getMethod()).thenReturn("POST");when(req.getParameter("accion")).thenReturn("eliminar");new AuthFilter().doFilter(req,res,chain);verify(res).sendError(403);verifyNoInteractions(chain);}
 @Test void requiresCsrf() throws Exception {user("ADMIN");when(req.getMethod()).thenReturn("POST");new AuthFilter().doFilter(req,res,chain);verify(res).sendError(403);verifyNoInteractions(chain);}
 @Test void acceptsValidCsrf() throws Exception {user("ADMIN");when(req.getMethod()).thenReturn("POST");when(req.getParameter("csrfToken")).thenReturn("token");new AuthFilter().doFilter(req,res,chain);verify(chain).doFilter(req,res);verify(res).setHeader("Cache-Control","no-store");}
 @Test void blocksDestructiveGet() throws Exception {user("ADMIN");when(req.getParameter("accion")).thenReturn("eliminar");new AuthFilter().doFilter(req,res,chain);verify(res).sendError(405);verifyNoInteractions(chain);}
 @Test void loginAlsoRequiresCsrf() throws Exception {when(req.getServletPath()).thenReturn("/login");when(req.getMethod()).thenReturn("POST");new AuthFilter().doFilter(req,res,chain);verify(res).sendError(403);verifyNoInteractions(chain);}
}
