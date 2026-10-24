# Arquitectura y cambios

## Diagnóstico inicial

El proyecto tenía MVC básico con modelos Persona/Alumno/Profesor/Curso/Usuario, DAO JDBC, tres servlets CRUD y seis vistas. Las fuentes convivían con `build`, `WEB-INF/classes`, JAR manuales y `WebContent` fuera del layout Maven. Faltaba login.jsp. UsuarioDAO filtraba ADMIN y comparaba claves en texto plano. La conexión estática se compartía entre hilos, no se cerraban recursos, se ignoraban excepciones, no había transacciones, se eliminaba por GET y las vistas interpolaban datos sin escape. El selector de profesor emitía `selected` dentro del texto de option.

## Organización final

- `src/main/java/model`: modelos existentes y Matricula. Se mantienen los métodos y nombres de propiedades originales para conservar el contrato de las vistas. Usuario sólo representa un principal sin contraseña.
- `src/main/java/controller`: servlets existentes y MatriculaServlet. CrudServlet comparte el flujo HTTP, validación, respuestas y Post/Redirect/Get sin introducir otro framework.
- `src/main/java/dao`: operaciones SQL preparadas, recursos try-with-resources y transacciones Jdbc. No hay una conexión permanente en el servlet. Las excepciones llegan a un manejo común; no se finge un guardado exitoso.
- `src/main/java/security`, `filter`, `utils`: BCrypt, autorización, CSRF, límites de login, configuración externa y validación. El filtro cubre todas las rutas; las vistas están bajo WEB-INF.
- `src/main/webapp`: JSP/JSTL y CSS local. Se conserva el contenido funcional de los formularios y listados; se reemplazó la dependencia de Tailwind por CDN para permitir CSP sin JavaScript externo. Los errores de formulario conservan los valores enviados, escapados.
- `src/main/resources`: valores no secretos. `sql`: esquema real, migración aditiva y demo. `src/test/java`: pruebas unitarias y de integración con sufijos separados.

El esquema usa persona(id_persona, nombre, apellido, edad, dni[8], correo), alumno(id_alumno, id_persona, cod_alumno[20], carrera), profesor(id_profesor, id_persona, especialidad, sueldo DECIMAL(10,2)), curso(id_curso, id_profesor, nombre_curso, creditos), usuario(id_usuario, username[50], password[100], rol[20]). Se añadió matricula(id_matricula, id_alumno, id_curso, periodo, estado, creado_en), con unicidad alumno/curso/período. No se convirtieron IDs ni se renombraron columnas existentes.

## Validaciones

Nombres/apellidos/carrera/especialidad/curso hasta 100 caracteres, correo con formato y hasta 100, DNI exactamente ocho dígitos, edad 1–120, código hasta 20, créditos 1–30, sueldo 0–99999999.99 con dos decimales, IDs enteros positivos. Período AAAA-1/AAAA-2 y estado ACTIVA/ANULADA/FINALIZADA. Se validan en servidor y nuevamente antes de escribir en DAO; los atributos HTML son una ayuda adicional.

## Límites operativos

La apertura/cierre por operación evita compartir conexiones, apropiado para el laboratorio. Si aumenta la carga, se puede incorporar un DataSource con pool manteniendo las fronteras transaccionales. El límite de intentos es local a cada instancia; un despliegue con varias instancias requiere almacenamiento coordinado. HTTP sólo se usa en localhost; producción requiere HTTPS, cookie Secure, cuenta SQL limitada, política de renovación de claves y respaldo programado. El usuario SQL root heredado del XAMPP tiene una incidencia documentada aparte.
