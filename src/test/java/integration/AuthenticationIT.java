package integration;
import dao.*;
import tools.DatabaseTool;
import security.Passwords;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
class AuthenticationIT {
 @BeforeEach void setup() throws Exception {TestDatabase.reset();}
 void user(String name,String password,String role){Jdbc.transaction(c->{Jdbc.insert(c,"INSERT INTO usuario(username,password,rol) VALUES(?,?,?)",name,password,role);return null;});}
 @Test void bcryptLoginRolesAndInjection(){
  String hash=Passwords.hash("DemoISAM2026!");for(String role:java.util.List.of("ADMIN","OPERADOR","CONSULTA"))user(role,hash,role);
  UsuarioDAO dao=new UsuarioDAO();assertEquals("OPERADOR",dao.login("OPERADOR","DemoISAM2026!").getRol());assertEquals("CONSULTA",dao.login("CONSULTA","DemoISAM2026!").getRol());assertNotNull(dao.login("ADMIN","DemoISAM2026!"));
  assertNull(dao.login("ADMIN","bad"));assertNull(dao.login("' OR 1=1 --","DemoISAM2026!"));assertNull(dao.login("missing","DemoISAM2026!"));user("badrole",hash,"ROOT");assertNull(dao.login("badrole","DemoISAM2026!"));
 }
 @Test void legacyMigrationIsAtomicAndIdempotent(){
  user("legacy","admin","ADMIN");assertNull(new UsuarioDAO().login("legacy","admin"));DatabaseTool.main(new String[]{"migrate-passwords"});
  assertNotNull(new UsuarioDAO().login("legacy","admin"));String first=Jdbc.read(c->Jdbc.one(c,"SELECT password FROM usuario WHERE username=?",rs->rs.getString(1),"legacy"));
  DatabaseTool.main(new String[]{"migrate-passwords"});assertEquals(first,Jdbc.read(c->Jdbc.one(c,"SELECT password FROM usuario WHERE username=?",rs->rs.getString(1),"legacy")));
 }
}
