# Validación de la entrega

Fecha de ejecución: 19 de octubre de 2026, zona America/Lima.

## Compilación y pruebas

- Maven Wrapper oficial 3.9.9, JDK Temurin 17.0.20.1, compilación con release=17.
- `mvnw.cmd clean verify`: BUILD SUCCESS. 46 pruebas unitarias y 12 de integración; cero errores, fallos u omisiones.
- Unitarias: matriz de roles, filtro, CSRF, BCrypt, validaciones y límite de intentos.
- Integración JDBC: autenticación y migración idempotente de claves, altas/edición/bajas, rollback de persona ante código duplicado, preservación de persona compartida y restricciones referenciales.
- Integración HTTP: WAR en Tomcat 9.0.123, todos los JSP de formularios/listados compilados, sesión rotada, cookies HttpOnly/SameSite, logout seguro, roles, GET sin borrado, XSS almacenado/reflejado y ciclo HTTP de alumno.
- WAR `target/CRUD.war`: bytecode major 61 (Java 17). Sólo dependencias de ejecución: BCrypt, JSTL, MySQL Connector/J y protobuf transitivo. Servlet API es provided; H2, Mockito, JUnit y Tomcat embebido no están dentro del WAR.
- Fallo solicitado `lab.fail=true`: exit code 1 confirmado. Ejecución con el valor normal: BUILD SUCCESS.

## Motor real y conservación

MariaDB 10.4.28 de XAMPP en 3306. Antes de los cambios había dos personas, un alumno, un profesor, un curso y un usuario. La migración SQL no borró ni renumeró filas y convirtió la cuenta original a BCrypt. Se cargó después una demostración adicional: dos personas, un alumno, un profesor, un curso, una matrícula y tres cuentas con los roles solicitados.

Se ejecutó `scripts/Smoke-Http.ps1` contra el Tomcat local y MariaDB real: creó, consultó, editó y eliminó exclusivamente sus propios registros temporales de alumno, profesor, curso y matrícula. Tras la prueba, se comparó SHA-256 del contenido ordenado de las seis tablas con el capturado inmediatamente antes: contenido idéntico. Quedaron cuatro personas, dos alumnos, dos profesores, dos cursos, una matrícula y cuatro usuarios, todos los usuarios con BCrypt.

La cuenta SQL limitada no pudo crearse porque mysql.global_priv tiene un índice corrupto. Esa tabla del servidor no se reparó ni se modificó. Credenciales SQL originales fuera del WAR y sólo escucha local de los servidores del laboratorio. Ver INCIDENCIAS.md antes de salir de localhost.

## Evidencias locales

Respaldo y logs fuera del proyecto: `C:/xampp/backups/CRUD-20261019-141729`. Incluye el original y colegio.sql anteriores a la migración, logs de compilación, fallo intencional y validación final. Reportes XML reproducibles en target/surefire-reports y target/failsafe-reports. No se subió información a GitHub.

## Jenkins verificado

Servidor Jenkins 2.580.1 en Java 21, sólo localhost:8081. Pipeline/Declarative, Git y JUnit instalados; herramienta JDK17 y nodo windows configurados. El validador declarativo respondió “Jenkinsfile successfully validated”. Job local: http://localhost:8081/job/CRUD-ISAM/ .

- Ejecución #1: FAILURE por SIMULAR_FALLO=true; 46 pruebas unitarias publicadas, una fallida intencionalmente. No se ejecutó empaquetado ni se publicó WAR.
- Ejecución #2: SUCCESS al desactivar la simulación. 58 pruebas JUnit aprobadas, cero fallos u omisiones. Artefacto target/CRUD.war archivado con fingerprint.
- Checkout local copia las fuentes al workspace de Jenkins. No se creó remoto Git ni se publicó nada en GitHub. Para checkout SCM, dejar LOCAL_SOURCE vacío y configurar el repositorio según JENKINS.md.
- El asistente inicial quedó completado y se cambió la contraseña temporal por una aleatoria. Acceso local en C:/xampp/secure/jenkins-access.json, con ACL restringida.
