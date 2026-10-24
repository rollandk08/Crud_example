# Laboratorio ISAM — Clase 3: herramientas DevOps

Material revisado: presentación de 19 diapositivas extraída del RAR aportado, “Herramientas DevOps y automatización”, sesión del viernes 23 de octubre de 2026, 19:00–21:30. El caso del material usa Northwind/PHP MVC/MySQL; esta práctica adapta sus objetivos al CRUD Java del usuario. El material se trató como referencia didáctica, no como instrucciones para modificar otros proyectos ni publicar contenido.

## Objetivo y secuencia

1. **19:00–19:15:** discutir el caso de instalar manualmente en 50 servidores. Identificar errores evitables con configuración reproducible, pruebas y artefactos versionados.
2. **19:15–19:50:** comparar herramientas. Git registra cambios; GitHub aloja repositorios; Jenkins orquesta compilación/pruebas/artefactos; Puppet mantiene estado deseado; Ansible automatiza tareas remotas; Kubernetes administra contenedores; AWS EC2 proporciona máquinas virtuales. No son sustitutos entre sí.
3. **19:50–20:35:** revisar `.gitignore`, iniciar Git local, registrar una versión y modificar sólo un texto de documentación para registrar una segunda. Consultar `git status`, `git diff`, `git log --oneline`. Configurar nombre/correo sólo si falta la identidad local; no publicar automáticamente.
4. **20:35–21:10:** ejecutar `mvnw.cmd clean verify`, inspeccionar JUnit y WAR y ejecutar el job Jenkins Windows descrito en JENKINS.md. El `sh php -l` del material se reemplaza por Maven/Java17 y `bat`, adecuados a este proyecto.
5. **21:10–21:30:** simular un fallo, corregirlo, comparar herramientas y recoger evidencias.

## Fallos reproducibles y corrección

| Simulación | Evidencia esperada | Corrección |
|---|---|---|
| `mvnw.cmd test "-Dlab.fail=true"` o SIMULAR_FALLO en Jenkins | Exit code no cero, test rojo, sin nuevo WAR exitoso publicado | Ejecutar `mvnw.cmd clean verify "-Dlab.fail=false"` o desmarcar el parámetro |
| Crear alumno con edad negativa, DNI incompleto o correo inválido | HTTP 400 y formulario con mensaje; no se inserta nada | Corregir campos y reenviar |
| Crear dos alumnos con el mismo código | HTTP 409 y rollback de la persona nueva | Usar un código único; no borrar registros para ocultar el problema |
| Guardar sin token CSRF o con token de una sesión anterior | HTTP 403 | Abrir otra vez el formulario y enviar el token de la sesión actual |
| OPERADOR intenta eliminar / CONSULTA intenta editar | HTTP 403, datos intactos | Usar una cuenta con el rol autorizado; no quitar el filtro |
| GET con `accion=eliminar` | HTTP 405, datos intactos | Usar el botón POST con token y rol ADMIN |
| Eliminar alumno/curso que tiene matrículas | HTTP 409, relación preservada | Revisar la dependencia; anular mantiene historia, eliminar sólo si es correcto y autorizado |
| Puerto Tomcat o Jenkins ocupado | Script informa la URL con puerto alternativo | Usar la URL impresa o elegir `-Port` libre |

Las pruebas de rollback, XSS, SQL injection y roles están automatizadas en src/test/java. No detener el MySQL compartido de XAMPP para simular un fallo: afectaría a otros proyectos; usar una instancia de prueba si se desea ejercitar indisponibilidad.

## Evidencias del alumno

Dos commits locales y captura de `git log --oneline`; tabla comparativa de herramientas; captura del pipeline verde, del fallo rojo y de su corrección; resultados JUnit y WAR archivado. En capturas no mostrar contraseñas, tokens, datos personales reales ni secretos de Jenkins. Ejemplos de preguntas: ¿Git y GitHub son lo mismo?, ¿qué hace un playbook?, ¿Jenkins equivale a Kubernetes?, ¿qué comprueba Maven verify?, ¿se necesita Kubernetes para este laboratorio?

El ejemplo Ansible del material requiere nodos Linux con apt y un controlador adecuado: no se ejecuta sobre XAMPP Windows. Kubernetes y AWS se discuten como opciones de operación; no son necesarios para compilar y ejecutar este CRUD local.

## Fuentes

- Presentación suministrada dentro de ISAM_Clase_03_DevOps_Herramientas.rar (diapositivas 1–19).
- https://git-scm.com/doc
- https://www.jenkins.io/doc/
- https://maven.apache.org/tools/wrapper/
- https://tomcat.apache.org/tomcat-9.0-doc/config/cookie-processor.html
