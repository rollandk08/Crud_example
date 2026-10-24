package dao;
import java.sql.*;
import utils.ConfigReader;
/** Una conexión por operación, nunca compartida entre hilos del servlet. */
public final class Conexion {
 private Conexion() { }
 public static Connection getConexion() throws SQLException {
  String url = ConfigReader.get("db.url"), user = ConfigReader.get("db.user");
  if (url == null || user == null) throw new SQLException("Configure DB_URL y DB_USER");
  // Tomcat inicializa DriverManager antes del classloader del WAR; cargar el driver aquí.
  if (url.startsWith("jdbc:mysql:")) {
   try { Class.forName("com.mysql.cj.jdbc.Driver"); }
   catch (ClassNotFoundException e) { throw new SQLException("Driver MySQL no disponible en el WAR", e); }
  }
  return DriverManager.getConnection(url, user, ConfigReader.get("db.password"));
 }
}
