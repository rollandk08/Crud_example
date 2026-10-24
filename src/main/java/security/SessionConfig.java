package security;
import javax.servlet.*;
import utils.ConfigReader;
public class SessionConfig implements ServletContextListener {
 public void contextInitialized(ServletContextEvent event){
  if(Boolean.parseBoolean(ConfigReader.get("session.cookie.secure"))) event.getServletContext().getSessionCookieConfig().setSecure(true);
 }
 public void contextDestroyed(ServletContextEvent event){
  com.mysql.cj.jdbc.AbandonedConnectionCleanupThread.checkedShutdown();
  java.util.Enumeration<java.sql.Driver> drivers=java.sql.DriverManager.getDrivers();
  while(drivers.hasMoreElements()){
   java.sql.Driver driver=drivers.nextElement();
   if(driver.getClass().getClassLoader()==getClass().getClassLoader())try{java.sql.DriverManager.deregisterDriver(driver);}catch(java.sql.SQLException e){event.getServletContext().log("No se pudo liberar el driver JDBC",e);}
  }
 }
}
