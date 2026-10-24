package model;
import java.io.Serializable;
/** Principal de sesión: nunca contiene la contraseña ni su hash. */
public class Usuario implements Serializable {
 private static final long serialVersionUID=1L;
 private int idUsuario; private String username,rol;
 public int getIdUsuario(){return idUsuario;} public void setIdUsuario(int v){idUsuario=v;}
 public String getUsername(){return username;} public void setUsername(String v){username=v;}
 public String getRol(){return rol;} public void setRol(String v){rol=v;}
}
