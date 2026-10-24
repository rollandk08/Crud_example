package security;
import java.util.Set;
public final class AccessPolicy {
 private AccessPolicy() { }
 public static boolean allowed(String role,String method,String action,String path) {
  if(role == null || !Set.of("ADMIN","OPERADOR","CONSULTA").contains(role)) return false;
  if("/logout".equals(path)) return "POST".equals(method);
  if("GET".equals(method) || "HEAD".equals(method)) return !Set.of("nuevo","editar").contains(action) || !"CONSULTA".equals(role);
  if(!"POST".equals(method) || "CONSULTA".equals(role)) return false;
  return !"eliminar".equals(action) || "ADMIN".equals(role);
 }
}
