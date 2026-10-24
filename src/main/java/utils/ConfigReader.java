package utils;
import java.io.*;
import java.nio.file.*;
import java.util.Properties;
/** Environment > JVM properties > external file > classpath defaults. */
public final class ConfigReader {
 private ConfigReader() { }
 public static String get(String key) {
  String env = System.getenv(key.toUpperCase(java.util.Locale.ROOT).replace('.', '_'));
  if (env != null) return env;
  String system = System.getProperty(key);
  if (system != null) return system;
  Properties p = new Properties();
  try (InputStream in = ConfigReader.class.getResourceAsStream("/config/application.properties")) {
   if (in != null) p.load(in);
   String file = System.getenv("APP_CONFIG");
   if (file == null || file.isBlank()) file = System.getProperty("app.config");
   if (file != null && !file.isBlank()) try (InputStream external = Files.newInputStream(Path.of(file))) { p.load(external); }
  } catch (IOException e) { throw new IllegalStateException("No se pudo cargar la configuración externa", e); }
  return p.getProperty(key);
 }
}
