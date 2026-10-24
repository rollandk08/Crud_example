package security;
import java.nio.charset.StandardCharsets;
import org.mindrot.jbcrypt.BCrypt;
public final class Passwords {
 private Passwords() { }
 private static final String DUMMY = BCrypt.hashpw("invalid-password-placeholder", BCrypt.gensalt(12));
 public static String hash(String password) {
  if(password == null || password.length()<12 || password.getBytes(StandardCharsets.UTF_8).length>72) throw new IllegalArgumentException("La clave requiere al menos 12 caracteres y máximo 72 bytes UTF-8.");
  return BCrypt.hashpw(password,BCrypt.gensalt(12));
 }
 public static boolean verify(String password,String hash) {
  if(password == null || password.getBytes(StandardCharsets.UTF_8).length>72) return false;
  boolean supported=hash != null && hash.matches("\\$2a\\$[0-9]{2}\\$[./A-Za-z0-9]{53}");
  try { boolean ok=BCrypt.checkpw(password,supported?hash:DUMMY); return supported && ok; }
  catch(IllegalArgumentException e){return false;}
 }
}
