package lab;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
/** Interruptor explícito para practicar un build rojo, desactivado por defecto. */
class PipelineFailureTest {
 @Test void simulatedFailure(){assertFalse(Boolean.getBoolean("lab.fail"),"Fallo de laboratorio solicitado; vuelva a ejecutar con lab.fail=false");}
}
