package utils;
import model.*;
import java.math.BigDecimal;
public final class Validation {
 private Validation() { }
 public static String text(String value, String label, int max) {
  if (value == null || value.isBlank() || value.trim().length() > max || value.chars().anyMatch(c -> Character.isISOControl(c)))
   throw new IllegalArgumentException(label + ": campo obligatorio, máximo " + max + " caracteres.");
  return value.trim();
 }
 public static int integer(String value, String label, int min, int max) {
  try { int n = Integer.parseInt(value); if (n >= min && n <= max) return n; }
  catch (NumberFormatException ignored) { }
  throw new IllegalArgumentException(label + ": debe estar entre " + min + " y " + max + ".");
 }
 public static int id(String value) { return integer(value, "ID", 1, Integer.MAX_VALUE); }
 public static int optionalId(String value) { return value == null || value.isBlank() ? 0 : id(value); }
 public static BigDecimal money(String value) {
  try { BigDecimal n = new BigDecimal(value); if (n.signum() >= 0 && n.compareTo(new BigDecimal("99999999.99")) <= 0 && n.scale() <= 2) return n; }
  catch (NumberFormatException | NullPointerException ignored) { }
  throw new IllegalArgumentException("Sueldo: importe inválido (0 a 99999999.99, dos decimales).");
 }
 public static void persona(Persona p) {
  p.setNombre(text(p.getNombre(), "Nombre", 100)); p.setApellido(text(p.getApellido(), "Apellido", 100));
  integer(Integer.toString(p.getEdad()), "Edad", 1, 120);
  if (p.getDni() == null || !p.getDni().matches("[0-9]{8}")) throw new IllegalArgumentException("DNI: se requieren 8 dígitos.");
  String email = text(p.getCorreo(), "Correo", 100);
  if (!email.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")) throw new IllegalArgumentException("Correo inválido.");
  p.setCorreo(email);
 }
 public static void alumno(Alumno a) {
  persona(a); a.setCodigoAlumno(text(a.getCodigoAlumno(), "Código", 20)); a.setCarrera(text(a.getCarrera(), "Carrera", 100));
 }
 public static void profesor(Profesor p) {
  persona(p); p.setEspecialidad(text(p.getEspecialidad(), "Especialidad", 100)); p.setSueldo(money(p.getSueldo() == null ? null : p.getSueldo().toPlainString()));
 }
 public static void curso(Curso c) {
  id(Integer.toString(c.getId_Profesor())); c.setNombre_Curso(text(c.getNombre_Curso(), "Curso", 100));
  integer(Integer.toString(c.getCreditos()), "Créditos", 1, 30);
 }
 public static void matricula(Matricula m) {
  id(Integer.toString(m.getIdAlumno())); id(Integer.toString(m.getIdCurso()));
  if (m.getPeriodo() == null || !m.getPeriodo().matches("[0-9]{4}-[12]")) throw new IllegalArgumentException("Período: formato AAAA-1 o AAAA-2.");
  if (!java.util.Set.of("ACTIVA", "ANULADA", "FINALIZADA").contains(m.getEstado() == null ? "" : m.getEstado())) throw new IllegalArgumentException("Estado inválido.");
 }
}
