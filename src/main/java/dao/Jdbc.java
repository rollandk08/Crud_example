package dao;
import java.sql.*;
import java.util.*;
public final class Jdbc {
 private Jdbc() { }
 @FunctionalInterface public interface Work<T> { T run(Connection c) throws SQLException; }
 @FunctionalInterface public interface Mapper<T> { T map(ResultSet rs) throws SQLException; }
 public static <T> T read(Work<T> work) {
  try (Connection c = Conexion.getConexion()) { return work.run(c); }
  catch (SQLException e) { throw new DataAccessException(e); }
 }
 public static <T> T transaction(Work<T> work) {
  return read(c -> {
   c.setAutoCommit(false);
   try { T result = work.run(c); c.commit(); return result; }
   catch (SQLException | RuntimeException e) {
    try { c.rollback(); } catch (SQLException rollback) { e.addSuppressed(rollback); }
    throw e;
   }
  });
 }
 private static PreparedStatement prepare(Connection c, String sql, Object... args) throws SQLException {
  PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
  try { for (int i = 0; i < args.length; i++) ps.setObject(i + 1, args[i]); return ps; }
  catch (SQLException e) { ps.close(); throw e; }
 }
 public static int update(Connection c, String sql, Object... args) throws SQLException {
  try (PreparedStatement ps = prepare(c, sql, args)) { return ps.executeUpdate(); }
 }
 public static int insert(Connection c, String sql, Object... args) throws SQLException {
  try (PreparedStatement ps = prepare(c, sql, args)) {
   ps.executeUpdate();
   try (ResultSet rs = ps.getGeneratedKeys()) {
    if (rs.next()) return rs.getInt(1);
    throw new SQLException("No se generó una clave");
   }
  }
 }
 public static <T> List<T> query(Connection c, String sql, Mapper<T> mapper, Object... args) throws SQLException {
  try (PreparedStatement ps = prepare(c, sql, args); ResultSet rs = ps.executeQuery()) {
   List<T> result = new ArrayList<>();
   while (rs.next()) result.add(mapper.map(rs));
   return result;
  }
 }
 public static <T> T one(Connection c, String sql, Mapper<T> mapper, Object... args) throws SQLException {
  List<T> rows = query(c, sql, mapper, args);
  return rows.isEmpty() ? null : rows.get(0);
 }
 public static void requireOne(int affected) {
  if (affected != 1) throw new NoSuchElementException("Registro no encontrado");
 }
}
