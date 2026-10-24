package security;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class LoginThrottleTest {
 @Test void limitsAttemptsAndResetsAfterSuccess(){LoginThrottle t=new LoginThrottle();for(int i=0;i<5;i++)assertTrue(t.acquire("local"));assertFalse(t.acquire("local"));assertTrue(t.acquire("other"));t.success("local");assertTrue(t.acquire("local"));}
}
