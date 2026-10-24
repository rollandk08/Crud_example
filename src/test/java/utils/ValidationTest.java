package utils;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import model.*;
import static org.junit.jupiter.api.Assertions.*;
class ValidationTest {
 @ParameterizedTest @ValueSource(strings={"0","-1","NaN","2147483648",""}) void invalidIds(String v){assertThrows(IllegalArgumentException.class,()->Validation.id(v));}
 @Test void limitsText(){assertEquals("Ana",Validation.text(" Ana ","Nombre",100));assertThrows(IllegalArgumentException.class,()->Validation.text(" ","Nombre",100));assertThrows(IllegalArgumentException.class,()->Validation.text("x".repeat(101),"Nombre",100));}
 @ParameterizedTest @ValueSource(strings={"-1","1.001","NaN","100000000",""}) void invalidSalary(String v){assertThrows(IllegalArgumentException.class,()->Validation.money(v));}
 @Test void validatesPerson(){Alumno a=new Alumno("Ana","Demo",20,"12345678","ana@example.test","A-1","Sistemas");Validation.alumno(a);a.setDni("123");assertThrows(IllegalArgumentException.class,()->Validation.alumno(a));a.setDni("12345678");a.setCorreo("a@bad");assertThrows(IllegalArgumentException.class,()->Validation.alumno(a));}
 @Test void validatesCreditsAndEnrollment(){Curso c=new Curso(1,"Java",3);Validation.curso(c);c.setCreditos(0);assertThrows(IllegalArgumentException.class,()->Validation.curso(c));Matricula m=new Matricula();m.setIdAlumno(1);m.setIdCurso(1);m.setPeriodo("2026-2");m.setEstado("ACTIVA");Validation.matricula(m);m.setPeriodo("2026-3");assertThrows(IllegalArgumentException.class,()->Validation.matricula(m));}
}
