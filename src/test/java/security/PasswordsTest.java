package security;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class PasswordsTest {
 @Test void hashesAndVerifies(){String hash=Passwords.hash("DemoISAM2026!");assertNotEquals("DemoISAM2026!",hash);assertTrue(hash.startsWith("$2a$12$"));assertTrue(Passwords.verify("DemoISAM2026!",hash));assertFalse(Passwords.verify("incorrecta",hash));}
 @Test void rejectsPlaintextAndUnknownHash(){assertFalse(Passwords.verify("admin","admin"));assertFalse(Passwords.verify("admin","$unknown"));assertFalse(Passwords.verify("admin",null));}
 @Test void enforcesLengthInBytes(){assertThrows(IllegalArgumentException.class,()->Passwords.hash("corta"));assertThrows(IllegalArgumentException.class,()->Passwords.hash("á".repeat(37)));assertFalse(Passwords.verify("x".repeat(73),"irrelevant"));}
 @Test void usesRandomSalt(){assertNotEquals(Passwords.hash("DemoISAM2026!"),Passwords.hash("DemoISAM2026!"));}
}
