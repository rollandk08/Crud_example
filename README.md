# CRUD Colegio — Java Web / ISAM

Se modernizó el proyecto existente, conservando sus paquetes `model`, `dao`, `controller`, sus rutas `/alumnos`, `/profesores`, `/cursos` y el modelo persona → alumno/profesor → curso. Se añadió `/matriculas`. El código fuente sigue en este directorio; se despliega exclusivamente el WAR a una instancia separada de Tomcat 9.

## Inicio rápido en este equipo (PowerShell)

```powershell
Set-Location C:\xampp\tomcat\webapps\CRUD
$env:JAVA_HOME='C:\xampp\devtools\jdk-17.0.20.1+1'
$env:Path="$env:JAVA_HOME\bin;$env:Path"
.\mvnw.cmd -v
.\mvnw.cmd clean verify
.\scripts\Start-Tomcat.ps1
.\scripts\Start-Jenkins.ps1
```

Aplicación: http://localhost:8080/CRUD/ . Jenkins: http://localhost:8081/ . MySQL/MariaDB: 127.0.0.1:3306, administrado desde XAMPP. Los scripts seleccionan otro puerto libre si es necesario y muestran la URL efectiva; nunca detienen un proceso ajeno. No iniciar simultáneamente el Tomcat 8.5 de XAMPP: el laboratorio ya usa Tomcat 9.

WAR: `target/CRUD.war`. El job ya preparado está en http://localhost:8081/job/CRUD-ISAM/ ; el acceso administrativo a Jenkins está en `C:/xampp/secure/jenkins-access.json`. Para añadir el Maven instalado a la terminal: `$env:Path="C:/xampp/devtools/apache-maven-3.9.9/bin;$env:Path"`. Con Maven en PATH, `mvn clean verify` realiza la misma compilación, pruebas y empaquetado. Wrapper oficial Maven 3.9.9 con checksum SHA-256; primera ejecución requiere Internet. En VS Code, abrir la raíz y permitir la importación Maven; usar JDK 17 en “Java: Configure Java Runtime”.

## Estado y respaldo

Antes de reorganizar se copiaron fuentes, JAR y clases originales y se exportó `colegio` a `C:\xampp\backups\CRUD-20261019-141729`. Los archivos antiguos también están en su subdirectorio `legacy`. Ese respaldo contiene información sensible y debe permanecer fuera de Git y del directorio público.

El esquema encontrado tiene tablas `persona`, `alumno`, `profesor`, `curso`, `usuario` en InnoDB. La migración añade `matricula` e índices únicos de DNI y código; conserva los registros existentes. Las contraseñas antiguas se migraron a BCrypt sin cambiar su valor de acceso. No se publicaron archivos en GitHub.

La cuenta original continúa disponible con el mismo usuario y contraseña. Se cargaron además los datos de demostración y las tres cuentas demo. Sus claves aleatorias están en `C:/xampp/secure/crud-demo-access.json`, con acceso local restringido; no se imprimen en este documento. El login rechaza contraseñas sin migrar. Para claves nuevas se exige un mínimo de 12 caracteres y máximo 72 bytes UTF-8.

## Configuración externa y base existente

Este equipo tiene `C:\xampp\secure\colegio.properties` fuera del WAR, con ACL restringida. Prioridad: variables `DB_URL`, `DB_USER`, `DB_PASSWORD` > propiedades JVM `db.*` > archivo `APP_CONFIG` o `-Dapp.config` > valores de conexión no secretos del classpath. No hay contraseña ni usuario MySQL predeterminado dentro del WAR.

**Incidencia del XAMPP encontrado:** `mysql.global_priv` reporta índice corrupto al intentar crear una cuenta limitada. No se reparó la tabla interna del servidor. La configuración local conserva temporalmente `root` sin clave, igual que el proyecto original, sólo para este laboratorio enlazado a localhost. Antes de usarlo fuera del equipo, el administrador debe respaldar/revisar MariaDB, reparar su tabla de privilegios y crear la cuenta restringida. No usar estas credenciales de laboratorio en producción. Ver `docs/INCIDENCIAS.md`.

Para otra instalación con `colegio` existente, primero hacer respaldo y aplicar la migración (se detiene ante duplicados; nunca los borra):

```powershell
.\scripts\Backup.ps1
.\scripts\Invoke-Sql.ps1 -SqlFile sql/migrations/V001__seguridad_matriculas.sql
# En un servidor de privilegios sano crea una cuenta con SELECT/INSERT/UPDATE/DELETE.
.\scripts\New-DatabaseConfig.ps1
$env:APP_CONFIG='C:\xampp\secure\colegio.properties'
.\mvnw.cmd compile exec:java '-Dexec.mainClass=tools.DatabaseTool' '-Dexec.args=migrate-passwords'
```

El comando de migración BCrypt es transaccional e idempotente. Si encuentra un hash ajeno o una clave que BCrypt no puede representar, cancela todo y pide un restablecimiento explícito; no hace login con texto plano ni usa SHA/MD5. El DDL MySQL hace commit implícito: respaldar antes; las migraciones son aditivas y reejecutables, no una reversión automática de DDL.

Para una instalación **vacía**, antes de la migración ejecutar:

```powershell
.\scripts\Invoke-Sql.ps1 -SqlFile sql/001_install.sql -Database ''
```

Los scripts SQL usan las longitudes y relaciones encontradas. No aplicar una instalación inventada sobre otro esquema. Si MySQL tiene clave administrativa, usar `-DefaultsExtraFile C:\ruta\mysql-admin.cnf` en los scripts SQL/respaldo/creación de cuenta; su formato es `[client]` seguido de `password=...`. Ese archivo debe quedar fuera del repositorio.

## Demostración opcional

Los datos demo son reejecutables y no sobrescriben filas existentes:

```powershell
.\scripts\Invoke-Sql.ps1 -SqlFile sql/002_demo.sql
$env:APP_CONFIG='C:\xampp\secure\colegio.properties'
$secret=Read-Host 'Clave de las cuentas demo (mínimo 12 caracteres)' -AsSecureString
$env:DEMO_PASSWORD=[System.Net.NetworkCredential]::new('',$secret).Password
.\mvnw.cmd compile exec:java '-Dexec.mainClass=tools.DatabaseTool' '-Dexec.args=demo-users'
Remove-Item Env:DEMO_PASSWORD
```

Usuarios: `demo_admin`, `demo_operador`, `demo_consulta`. La herramienta no cambia contraseñas ni roles de cuentas que ya existan. Para restablecer una clave conocida:

```powershell
$env:RESET_USERNAME='demo_admin'
$secret=Read-Host 'Nueva clave' -AsSecureString
$env:RESET_PASSWORD=[System.Net.NetworkCredential]::new('',$secret).Password
.\mvnw.cmd compile exec:java '-Dexec.mainClass=tools.DatabaseTool' '-Dexec.args=reset-password'
Remove-Item Env:RESET_PASSWORD,Env:RESET_USERNAME
```

## Seguridad y permisos

| Operación | ADMIN | OPERADOR | CONSULTA |
|---|---|---|---|
| Listar | Sí | Sí | Sí |
| Crear / editar | Sí | Sí | No |
| Eliminar | Sí | No | No |
| Cerrar sesión por POST | Sí | Sí | Sí |

El filtro aplica la matriz a peticiones directas, además de ocultar botones. Ningún GET elimina registros ni cierra sesión. Todos los POST, incluido login, exigen un token CSRF de sesión. Al autenticar se invalida la sesión anterior y se genera otra; expiración de 15 minutos, cookies HttpOnly, SameSite=Lax y transporte exclusivo por cookies. En HTTPS, activar `session.cookie.secure=true` en el archivo externo y reiniciar Tomcat; no activarlo en el laboratorio HTTP porque el navegador no enviaría la sesión.

JSP bajo WEB-INF, salida con `c:out` (también atributos), SQL preparado, CSP sin scripts externos ni inline, no-store y errores públicos sin trazas. Intentos de login limitados a cinco por IP cada cinco minutos por instancia; detrás de un proxy sólo confiar en direcciones reenviadas mediante configuración explícita del contenedor. El principal en sesión no guarda hashes ni claves.

Las actualizaciones de alumno/profesor obtienen `id_persona` desde la BD: no confían en campos ocultos. Guardar persona y su relación es atómico. Las claves foráneas impiden borrar alumnos/cursos con matrículas o profesores con cursos; el usuario recibe 409. Anular una matrícula conserva su registro; eliminarla es una acción ADMIN explícita.

## Pruebas

```powershell
.\mvnw.cmd test                              # Unitarias (*Test)
.\mvnw.cmd clean verify                      # Unitarias + integración (*IT) + WAR
.\mvnw.cmd test '-Dlab.fail=true'             # Fallo intencional, salida distinta de 0
.\mvnw.cmd clean verify '-Dlab.fail=false'    # Corrección y WAR verificado
```

Surefire publica `target/surefire-reports`; Failsafe publica `target/failsafe-reports`. Las pruebas automáticas fuerzan H2 en memoria, incluso si hay credenciales de producción en el entorno. Incluyen autenticación BCrypt, SQL injection, roles, CSRF, cambio de sesión, logout, validaciones, rollback, claves foráneas y CRUD. La integración HTTP despliega el WAR en Tomcat 9 real embebido, compila todos los JSP y comprueba XSS almacenado/reflejado. H2 no sustituye la validación contra MySQL/MariaDB; el informe de ejecución registra también la prueba local del motor real. Para repetirla opcionalmente, usar `scripts/Smoke-Http.ps1` después de crear las cuentas demo; sólo crea y elimina sus propios registros de prueba.

## Jenkins, GitHub y clase 3

Ver `docs/JENKINS.md`, `docs/LABORATORIO_ISAM_CLASE_3.md`, `docs/ARQUITECTURA.md` y `docs/VALIDACION.md`. El Jenkinsfile compila, prueba, empaqueta y archiva; no despliega, no modifica MySQL y no hace push.

Para detener únicamente las instancias del laboratorio:

```powershell
.\scripts\Stop-Lab.ps1 -Service Tomcat
.\scripts\Stop-Lab.ps1 -Service Jenkins
```
