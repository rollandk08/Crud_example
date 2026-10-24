package tools;
import dao.*;
import security.Passwords;
import org.mindrot.jbcrypt.BCrypt;
import java.util.*;
/** Herramienta administrativa de consola; no está expuesta por HTTP. */
public final class DatabaseTool {
 private record Credential(int id,String hash) { }
 public static void main(String[] args) {
  try {execute(args);}finally{com.mysql.cj.jdbc.AbandonedConnectionCleanupThread.checkedShutdown();}
 }
 private static void execute(String[] args) {
  if(args.length!=1)throw new IllegalArgumentException("Uso: migrate-passwords | demo-users | reset-password");
  switch(args[0]) {
   case "migrate-passwords" -> {
    int migrated=Jdbc.transaction(c -> {
     List<Credential> rows=Jdbc.query(c,"SELECT id_usuario,password FROM usuario FOR UPDATE",rs -> new Credential(rs.getInt(1),rs.getString(2)));
     int count=0;
     for(Credential row:rows){
      if(row.hash().matches("\\$2a\\$[0-9]{2}\\$[./A-Za-z0-9]{53}"))continue;
      if(row.hash().startsWith("$") || row.hash().isEmpty() || row.hash().getBytes(java.nio.charset.StandardCharsets.UTF_8).length>72) throw new IllegalArgumentException("Hash desconocido o clave no migrable: use reset-password para el ID "+row.id());
      // Preserva la clave antigua, incluso si es débil; las claves nuevas exigen 12 caracteres.
      Jdbc.requireOne(Jdbc.update(c,"UPDATE usuario SET password=? WHERE id_usuario=? AND password=?",BCrypt.hashpw(row.hash(),BCrypt.gensalt(12)),row.id(),row.hash()));count++;
     }
     return count;
    });
    System.out.println("Cuentas migradas a BCrypt: "+migrated);
   }
   case "demo-users" -> {
    String hash=Passwords.hash(System.getenv("DEMO_PASSWORD"));
    Jdbc.transaction(c -> {
     for(String role:List.of("ADMIN","OPERADOR","CONSULTA")){
      String username="demo_"+role.toLowerCase(Locale.ROOT);
      Jdbc.update(c,"INSERT INTO usuario(username,password,rol) SELECT ?,?,? WHERE NOT EXISTS(SELECT 1 FROM usuario WHERE username=?)",username,hash,role,username);
     }return null;
    });
    System.out.println("Usuarios demo preparados; no se sobrescribieron cuentas existentes.");
   }
   case "reset-password" -> {
    String username=utils.Validation.text(System.getenv("RESET_USERNAME"),"Usuario",50);
    String hash=Passwords.hash(System.getenv("RESET_PASSWORD"));
    Jdbc.transaction(c -> {Jdbc.requireOne(Jdbc.update(c,"UPDATE usuario SET password=? WHERE username=?",hash,username));return null;});
    System.out.println("Clave actualizada.");
   }
   default -> throw new IllegalArgumentException("Comando no reconocido");
  }
 }
}
