# Jenkins en Windows

## Runtime y puertos

Este equipo dispone de JDK 17 en `C:\xampp\devtools\jdk-17.0.20.1+1`, JDK 21 en `C:\xampp\devtools\jdk-21.0.12.1+1`, Tomcat 9.0.123 y `C:\xampp\devtools\jenkins.war`. El WAR Jenkins descargado es 2.580.1 y se verificó su SHA-256. Las distribuciones Java y Tomcat se verificaron con los checksums oficiales. Son herramientas externas al proyecto, no JAR manuales de la aplicación.

Jenkins actual requiere Java 21 o 25; compilar el proyecto con Java 17 es independiente del Java que ejecuta Jenkins. El script Start-Jenkins usa Java 21; el Jenkinsfile selecciona la herramienta JDK17 y ejecuta Maven Wrapper por `bat`, sin Maven Integration Plugin. Referencias: https://www.jenkins.io/doc/book/platform-information/support-policy-java/ y https://www.jenkins.io/doc/book/pipeline/syntax/ .

```powershell
.\scripts\Start-Jenkins.ps1
```

Escucha sólo en 127.0.0.1:8081. Si está ocupado, imprime otro puerto; también lo guarda en `C:\xampp\isam-lab\jenkins-home\port.txt`. Tomcat usa 8080; MySQL usa 3306. No desplegar jenkins.war dentro del Tomcat del CRUD. Para nuevas máquinas descargar JDK 17 y 21 desde Adoptium, Tomcat 9 desde tomcat.apache.org y Jenkins LTS desde jenkins.io, comprobar sus hashes y pasar sus rutas a los scripts.

## Estado preparado en este equipo

Los plugins Pipeline/Declarative, Git y JUnit ya están instalados; JDK17 y la etiqueta windows están configurados. El asistente inicial se completó conservando autenticación y CSRF, y se sustituyó la clave temporal inicial por una clave aleatoria de administrador. Acceso local: `C:/xampp/secure/jenkins-access.json` (usuario admin). El job `http://localhost:8081/job/CRUD-ISAM/` ya contiene el Jenkinsfile. No necesita repetir esta configuración; los pasos siguientes sirven para otro Jenkins vacío. El archivo initialAdminPassword de la instalación inicial ya no es la clave vigente.

## Configuración inicial en otra instalación

1. Abrir la URL indicada. Desbloquear con el contenido local de `C:\xampp\isam-lab\jenkins-home\secrets\initialAdminPassword`. No agregarlo a Git ni compartirlo en capturas.
2. Instalar los plugins Pipeline (workflow-aggregator), Pipeline: Declarative, Git y JUnit, y crear su cuenta administrativa. Conservar autenticación y protección CSRF de Jenkins.
3. En Manage Jenkins → Tools → JDK installations, añadir **JDK17**, desmarcar instalación automática y usar `C:\xampp\devtools\jdk-17.0.20.1+1`.
4. En Manage Jenkins → Nodes → Built-In Node → Configure, agregar la etiqueta **windows** y al menos un executor para el laboratorio. En un uso real, ejecutar los builds en un agente Windows separado con permisos limitados.

## Job local sin publicar

Crear un job **Pipeline** llamado `CRUD-ISAM`. En Definition seleccionar Pipeline script y pegar el Jenkinsfile completo. `LOCAL_SOURCE` apunta por defecto a este proyecto; la etapa Checkout copia sólo fuentes, scripts y configuración Maven al workspace Jenkins. No copia los respaldos, credenciales externas ni el target del desarrollador. Las pruebas usan H2 aislado y puertos HTTP temporales, por lo que Jenkins no necesita acceso administrativo a MySQL.

Ejecutar Build Now. Deben verse Checkout → Compilación Maven → Pruebas unitarias → Empaquetado WAR → Pruebas de integración. Los resultados JUnit se publican también en builds fallidos. Un build exitoso archiva `CRUD.war` con fingerprint. No hay etapa de deploy ni push.

Para simular fallo, usar Build with Parameters, marcar SIMULAR_FALLO y ejecutar. El test de laboratorio falla, Jenkins marca rojo y no publica un nuevo WAR exitoso. Desmarcar el parámetro y repetir para volver a verde. No modificar las pruebas de seguridad para forzar el build.

## Git y GitHub opcionales

Primero revisar `.gitignore` y qué archivos entrarían. Los comandos siguientes son manuales: no se ejecuta ningún push automáticamente.

```powershell
git init
git status --short
git add .
git diff --cached --stat
git commit -m "Moderniza CRUD Colegio con Maven y seguridad"
git log --oneline
# Crear un repositorio privado vacío en GitHub y usar su URL real:
git branch -M main
git remote add origin https://github.com/USUARIO/REPOSITORIO.git
# Ejecutar sólo cuando decida publicarlo:
git push -u origin main
```

En Jenkins, cambiar Definition a Pipeline script from SCM, Git, URL real, rama `*/main`, Script Path `Jenkinsfile`; dejar `LOCAL_SOURCE` vacío para activar `checkout scm`. Para repositorios privados, guardar el token o clave SSH en Jenkins Credentials y seleccionar su credentialsId en la configuración SCM; no incrustar tokens en URL, Jenkinsfile o pom. Un webhook es opcional; no exponer Jenkins local a Internet para esta práctica.

Los secretos de aplicación no son necesarios para el pipeline actual. Si se añade una integración externa en el futuro, inyectarlos sólo dentro del bloque necesario usando Credentials Binding y una base de pruebas separada. No pasar claves con `-D...` porque quedarían visibles en comandos y logs.

## Diagnóstico

- JAVA_HOME no existe o apunta a Java 8: configurar JDK17 en Tools. No confundirlo con Java 21 del proceso Jenkins.
- Puerto en uso: consultar `Get-NetTCPConnection -State Listen`; los scripts eligen otro libre y muestran la URL.
- Error de descarga Maven: comprobar HTTPS/proxy y acceso a repo.maven.apache.org. La primera ejecución descarga dependencias; siguientes usan caché.
- JSP/ServletException: revisar logs de Tomcat; la respuesta pública sólo muestra una referencia. Un WAR construido con Tomcat 10/jakarta no corresponde a este proyecto javax.servlet/Tomcat 9.
- Error MySQL: revisar XAMPP, archivo externo, base y privilegios; Jenkins por defecto no depende de MySQL.
