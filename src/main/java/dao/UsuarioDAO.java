package dao;
import model.Usuario;
import security.Passwords;
import java.util.Set;
public class UsuarioDAO {
 private record Credential(int id,String username,String hash,String role) { }
 public Usuario login(String username,String password) {
  Credential row=Jdbc.read(c -> Jdbc.one(c,"SELECT id_usuario,username,password,rol FROM usuario WHERE username=?",rs -> new Credential(rs.getInt(1),rs.getString(2),rs.getString(3),rs.getString(4)),username));
  boolean verified=Passwords.verify(password,row==null?null:row.hash());
  if(!verified || row==null || !Set.of("ADMIN","OPERADOR","CONSULTA").contains(row.role())) return null;
  Usuario u=new Usuario(); u.setIdUsuario(row.id()); u.setUsername(row.username()); u.setRol(row.role()); return u;
 }
}
