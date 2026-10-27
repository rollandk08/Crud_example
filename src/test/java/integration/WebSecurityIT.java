package integration;
import java.net.*;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.regex.*;
import org.apache.catalina.startup.Tomcat;
import org.junit.jupiter.api.*;
import dao.*;
import model.*;
import security.Passwords;
import static org.junit.jupiter.api.Assertions.*;
/** HTTP real contra el WAR en Tomcat 9, JSP/JSTL incluidos. Sólo H2 en memoria. */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class WebSecurityIT {
 Tomcat tomcat;String base;int alumno,curso,profesor;
 @BeforeAll void start() throws Exception {
  TestDatabase.reset();Alumno a=TestDatabase.alumno("A-HTTP","99000001");a.setNombre("<script>alert(1)</script>");new AlumnoDAO().actualizar(a);alumno=a.getId_Alumno();
  Profesor p=TestDatabase.profesor();profesor=p.getId_Profesor();Curso c=TestDatabase.curso(p);curso=c.getId_Curso();TestDatabase.matricula(a,c);
  String hash=Passwords.hash("DemoISAM2026!");Jdbc.transaction(db->{for(String role:List.of("ADMIN","OPERADOR","CONSULTA"))Jdbc.insert(db,"INSERT INTO usuario(username,password,rol) VALUES(?,?,?)",role,hash,role);return null;});
  tomcat=new Tomcat();Path serverBase=Files.createTempDirectory("colegio-tomcat-");Files.createDirectories(serverBase.resolve("webapps"));tomcat.setBaseDir(serverBase.toString());tomcat.setPort(0);tomcat.getConnector().setProperty("address","127.0.0.1");
  var context=tomcat.addWebapp("/CRUD",Path.of("target/CRUD.war").toAbsolutePath().toString());context.setParentClassLoader(getClass().getClassLoader());
  tomcat.start();assertTrue(context.getState().isAvailable(),"El WAR debe iniciar correctamente");base="http://127.0.0.1:"+tomcat.getConnector().getLocalPort()+"/CRUD";
 }
 @AfterAll void stop() throws Exception {if(tomcat!=null){tomcat.stop();tomcat.destroy();}}
 class Browser {
  CookieManager cookies=new CookieManager(null,CookiePolicy.ACCEPT_ALL);
  HttpClient client=HttpClient.newBuilder().cookieHandler(cookies).followRedirects(HttpClient.Redirect.NEVER).build();
  HttpResponse<String> get(String path) throws Exception {return client.send(HttpRequest.newBuilder(URI.create(base+path)).GET().build(),HttpResponse.BodyHandlers.ofString());}
  HttpResponse<String> post(String path,Map<String,String> fields) throws Exception {
   StringJoiner body=new StringJoiner("&");fields.forEach((k,v)->body.add(URLEncoder.encode(k,StandardCharsets.UTF_8)+"="+URLEncoder.encode(v,StandardCharsets.UTF_8)));
   return client.send(HttpRequest.newBuilder(URI.create(base+path)).header("Content-Type","application/x-www-form-urlencoded").POST(HttpRequest.BodyPublishers.ofString(body.toString())).build(),HttpResponse.BodyHandlers.ofString());
  }
  String token(String html){Matcher m=Pattern.compile("name=\"csrfToken\" value=\"([^\"]+)\"").matcher(html);assertTrue(m.find(),html);return m.group(1);}
  String login(String role) throws Exception {String csrf=token(get("/login").body());assertEquals(302,post("/login",Map.of("username",role,"password","DemoISAM2026!","csrfToken",csrf)).statusCode());return token(get("/").body());}
  String session(){return cookies.getCookieStore().getCookies().stream().filter(c->c.getName().equals("JSESSIONID")).map(HttpCookie::getValue).findFirst().orElseThrow();}
 }
 @Test void navigationAndButtonsRenderUtf8() throws Exception {
  Browser b=new Browser();b.login("ADMIN");
  for(String path:List.of("/","/alumnos","/profesores","/cursos","/matriculas","/alumnos?accion=nuevo","/profesores?accion=nuevo","/cursos?accion=nuevo","/matriculas?accion=nuevo")){
   var response=b.get(path);assertEquals(200,response.statusCode(),path);
   assertTrue(response.headers().firstValue("content-type").orElse("").toLowerCase(Locale.ROOT).contains("charset=utf-8"),path);
   String html=response.body();
   for(String text:List.of("Colegio · ISAM","Matrículas","Cerrar sesión"))assertTrue(html.contains(text),path+": "+text);
   assertFalse(html.contains("Ã"),path);assertFalse(html.contains("Â"),path);assertFalse(html.contains("\uFFFD"),path);
  }
 }
 @Test void loginCsrfFixationAndLogout() throws Exception {
  Browser b=new Browser();assertEquals(302,b.get("/alumnos").statusCode());HttpResponse<String> page=b.get("/login");assertEquals(200,page.statusCode());
  String cookie=page.headers().firstValue("set-cookie").orElseThrow();assertTrue(cookie.contains("HttpOnly"));assertTrue(cookie.contains("SameSite=Lax"));String oldSession=b.session();String csrf=b.token(page.body());
  assertEquals(403,b.post("/login",Map.of("username","ADMIN","password","DemoISAM2026!")).statusCode());
  assertEquals(401,b.post("/login",Map.of("username","ADMIN","password","incorrecta","csrfToken",csrf)).statusCode());
  assertEquals(302,b.post("/login",Map.of("username","ADMIN","password","DemoISAM2026!","csrfToken",csrf)).statusCode());assertNotEquals(oldSession,b.session());
  var old=HttpClient.newHttpClient().send(HttpRequest.newBuilder(URI.create(base+"/alumnos")).header("Cookie","JSESSIONID="+oldSession).GET().build(),HttpResponse.BodyHandlers.ofString());assertEquals(302,old.statusCode());
  assertEquals(405,b.get("/logout").statusCode());assertEquals(403,b.post("/logout",Map.of("csrfToken",csrf)).statusCode());
  String current=b.token(b.get("/").body());assertEquals(302,b.post("/logout",Map.of("csrfToken",current)).statusCode());assertEquals(302,b.get("/alumnos").statusCode());
 }
 @Test void allJspFormsCompileAndEscapeStoredAndReflectedXss() throws Exception {
  Browser b=new Browser();String csrf=b.login("ADMIN");
  for(String module:List.of("alumnos","profesores","cursos","matriculas")){assertEquals(200,b.get("/"+module).statusCode(),module);assertEquals(200,b.get("/"+module+"?accion=nuevo").statusCode(),module);}
  assertEquals(200,b.get("/alumnos?accion=editar&id="+alumno).statusCode());assertEquals(200,b.get("/profesores?accion=editar&id="+profesor).statusCode());assertEquals(200,b.get("/cursos?accion=editar&id="+curso).statusCode());assertEquals(200,b.get("/matriculas?accion=editar&id=1").statusCode());
  String html=b.get("/alumnos").body();assertFalse(html.contains("<script>alert(1)</script>"));assertTrue(html.contains("&lt;script&gt;"));
  var invalid=b.post("/alumnos",Map.of("csrfToken",csrf,"nombre","\"><script>alert(9)</script>","apellido","Demo","edad","bad","dni","99000009","correo","ana@example.test","cod_alumno","NEW","carrera","Sistemas"));
  assertEquals(400,invalid.statusCode());assertFalse(invalid.body().contains("<script>alert(9)</script>"));assertTrue(invalid.body().contains("&lt;script&gt;"));
  assertEquals(404,b.get("/WEB-INF/views/alumnos/listar.jsp").statusCode());assertEquals(400,b.get("/alumnos?accion=editar&id=bad").statusCode());
 }
 @Test void roleAndCsrfRestrictionsAndGetNeverDelete() throws Exception {
  Browser consulta=new Browser();String readToken=consulta.login("CONSULTA");assertEquals(200,consulta.get("/matriculas").statusCode());assertEquals(403,consulta.get("/alumnos?accion=nuevo").statusCode());assertEquals(403,consulta.post("/alumnos",Map.of("csrfToken",readToken)).statusCode());
  Browser operator=new Browser();String opToken=operator.login("OPERADOR");assertEquals(403,operator.post("/alumnos",Map.of("accion","eliminar","id",Integer.toString(alumno),"csrfToken",opToken)).statusCode());
  Browser admin=new Browser();String csrf=admin.login("ADMIN");assertEquals(405,admin.get("/alumnos?accion=eliminar&id="+alumno).statusCode());assertNotNull(new AlumnoDAO().buscarPorId(alumno));
  assertEquals(403,admin.post("/cursos",Map.of("accion","eliminar","id",Integer.toString(curso),"csrfToken","wrong")).statusCode());
  var conflict=admin.post("/alumnos",Map.of("accion","eliminar","id",Integer.toString(alumno),"csrfToken",csrf));assertEquals(409,conflict.statusCode());assertFalse(conflict.body().contains("SQLException"));assertNotNull(new AlumnoDAO().buscarPorId(alumno));
 }
 @Test void httpCreateUpdateValidationAndDelete() throws Exception {
  Browser b=new Browser();String csrf=b.login("OPERADOR");Map<String,String> fields=new HashMap<>(Map.of("csrfToken",csrf,"nombre","Prueba","apellido","HTTP","edad","22","dni","99000003","correo","http@example.test","cod_alumno","HTTP-NEW","carrera","Sistemas"));
  assertEquals(302,b.post("/alumnos",fields).statusCode());Alumno a=new AlumnoDAO().listar().stream().filter(v->v.getCodigoAlumno().equals("HTTP-NEW")).findFirst().orElseThrow();
  fields.put("id_alumno",Integer.toString(a.getId_Alumno()));fields.put("nombre","Modificado");assertEquals(302,b.post("/alumnos",fields).statusCode());assertEquals("Modificado",new AlumnoDAO().buscarPorId(a.getId_Alumno()).getNombre());
  fields.put("edad","-1");assertEquals(400,b.post("/alumnos",fields).statusCode());assertEquals(22,new AlumnoDAO().buscarPorId(a.getId_Alumno()).getEdad());
  Browser admin=new Browser();String token=admin.login("ADMIN");assertEquals(302,admin.post("/alumnos",Map.of("accion","eliminar","id",Integer.toString(a.getId_Alumno()),"csrfToken",token)).statusCode());assertNull(new AlumnoDAO().buscarPorId(a.getId_Alumno()));
 }
}
