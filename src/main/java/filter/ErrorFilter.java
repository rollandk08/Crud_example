package filter;
import java.io.IOException;
import java.util.NoSuchElementException;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.servlet.*;
import javax.servlet.http.*;
import dao.DataAccessException;
public class ErrorFilter implements Filter {
 private static final Logger LOG=Logger.getLogger(ErrorFilter.class.getName());
 public void doFilter(ServletRequest request,ServletResponse response,FilterChain chain) throws IOException,ServletException {
  try {chain.doFilter(request,response);}
  catch(NoSuchElementException e){((HttpServletResponse)response).sendError(404);}
  catch(DataAccessException e){
   String ref=UUID.randomUUID().toString(); LOG.log(Level.SEVERE,"Operación de datos fallida; referencia "+ref,e);
   request.setAttribute("errorRef",ref); ((HttpServletResponse)response).sendError(e.isConflict()?409:503);
  }
  catch(RuntimeException | ServletException e){
   String ref=UUID.randomUUID().toString(); LOG.log(Level.SEVERE,"Error interno; referencia "+ref,e);
   request.setAttribute("errorRef",ref); ((HttpServletResponse)response).sendError(500);
  }
 }
}




