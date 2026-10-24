package dao;
public class DataAccessException extends RuntimeException {
 public DataAccessException(Throwable cause) { super("No se pudo completar la operación de datos", cause); }
 public boolean isConflict() {
  return getCause() instanceof java.sql.SQLException s && s.getSQLState() != null && s.getSQLState().startsWith("23");
 }
}
