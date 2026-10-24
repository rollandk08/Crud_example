# Incidencia externa: tabla de privilegios de XAMPP

Al crear un usuario SQL limitado, MariaDB 10.4.28 devolvió:

```
ERROR 1034 (HY000): Index for table 'global_priv' is corrupt; try to repair it
```

La lectura/escritura de las tablas InnoDB de `colegio` funciona. Esta tabla interna pertenece al servidor completo y puede afectar a otras aplicaciones; no se modificó ni se reparó automáticamente como parte del CRUD. El archivo externo de este laboratorio conserva temporalmente el acceso local root sin clave del proyecto original.

El administrador debe respaldar todas las bases y, con una ventana de mantenimiento, revisar `CHECK TABLE mysql.global_priv`. La reparación depende del estado de Aria y de los archivos del servidor; no ejecutar reparaciones ni reemplazar la carpeta mysql/data sin un respaldo recuperable. Consultar la documentación de MariaDB correspondiente a esa versión y actualizar el servidor cuando proceda.

Después de resolver la incidencia, generar otro archivo con una cuenta restringida:

```powershell
.\scripts\New-DatabaseConfig.ps1 -AppUser colegio_crud -ConfigFile C:\xampp\secure\colegio-limitado.properties
.\scripts\Stop-Lab.ps1 -Service Tomcat
.\scripts\Start-Tomcat.ps1 -ConfigFile C:\xampp\secure\colegio-limitado.properties
```

El script concede SELECT, INSERT, UPDATE y DELETE sólo sobre `colegio`, sin DDL ni privilegios globales. No elimina ni cambia usuarios existentes. No introducir el archivo de credenciales en Git.
