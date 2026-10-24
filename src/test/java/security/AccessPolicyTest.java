package security;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import static org.junit.jupiter.api.Assertions.*;
class AccessPolicyTest {
 @ParameterizedTest @CsvSource({
 "ADMIN,GET,listar,true","ADMIN,GET,nuevo,true","ADMIN,POST,guardar,true","ADMIN,POST,eliminar,true",
 "OPERADOR,GET,listar,true","OPERADOR,GET,editar,true","OPERADOR,POST,guardar,true","OPERADOR,POST,eliminar,false",
 "CONSULTA,GET,listar,true","CONSULTA,HEAD,listar,true","CONSULTA,GET,nuevo,false","CONSULTA,GET,editar,false","CONSULTA,POST,guardar,false","CONSULTA,POST,eliminar,false",
 "ROOT,GET,listar,false","ADMIN,PUT,guardar,false"})
 void roleMatrix(String role,String method,String action,boolean allowed){assertEquals(allowed,AccessPolicy.allowed(role,method,action,"/alumnos"));}
 @ParameterizedTest @CsvSource({"ADMIN,POST,true","OPERADOR,POST,true","CONSULTA,POST,true","ADMIN,GET,false"})
 void logout(String role,String method,boolean allowed){assertEquals(allowed,AccessPolicy.allowed(role,method,"listar","/logout"));}
}
