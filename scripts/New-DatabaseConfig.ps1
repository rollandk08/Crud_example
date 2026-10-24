param(
 [string]$ConfigFile='C:/xampp/secure/colegio.properties',
 [string]$AppUser='colegio_app',
 [string]$Database='colegio',
 [string]$AdminUser='root',
 [string]$DefaultsExtraFile
)
$ErrorActionPreference='Stop'
if($AppUser -notmatch '^[a-zA-Z0-9_]+$' -or $Database -notmatch '^[a-zA-Z0-9_]+$'){throw 'Nombre SQL inválido'}
if(Test-Path -LiteralPath $ConfigFile){Write-Output 'La configuración ya existe; no se modificó.';return}
$mysqlArgs=@()
if($DefaultsExtraFile){$mysqlArgs += "--defaults-extra-file=$((Resolve-Path -LiteralPath $DefaultsExtraFile).Path)"}
$mysqlArgs += @("--user=$AdminUser",'--host=127.0.0.1','--batch','--skip-column-names')
$existing=& C:/xampp/mysql/bin/mysql.exe @mysqlArgs --execute="SELECT COUNT(*) FROM mysql.user WHERE User='$AppUser'"
if($LASTEXITCODE -ne 0){throw 'No se pudo comprobar el usuario SQL'}
if([int]$existing -gt 0){throw 'El usuario SQL ya existe. Cree el archivo externo con su contraseña actual o use otro AppUser.'}
$bytes=New-Object byte[] 32
$rng=[Security.Cryptography.RandomNumberGenerator]::Create();$rng.GetBytes($bytes);$rng.Dispose()
$password=[Convert]::ToBase64String($bytes)
$sql="CREATE USER '$AppUser'@'localhost' IDENTIFIED BY '$password'; GRANT SELECT,INSERT,UPDATE,DELETE ON ``$Database``.* TO '$AppUser'@'localhost';"
$sql | & C:/xampp/mysql/bin/mysql.exe @mysqlArgs
if($LASTEXITCODE -ne 0){throw 'No se creó el usuario de aplicación'}
New-Item -ItemType Directory -Force (Split-Path $ConfigFile -Parent) | Out-Null
$config="db.url=jdbc:mysql://127.0.0.1:3306/$Database`?connectionTimeZone=UTC&connectTimeout=5000&socketTimeout=10000`ndb.user=$AppUser`ndb.password=$password`nsession.cookie.secure=false`n"
[IO.File]::WriteAllText($ConfigFile,$config,[Text.UTF8Encoding]::new($false))
$acl=Get-Acl -LiteralPath $ConfigFile
$acl.SetAccessRuleProtection($true,$false)
foreach($identity in @([Security.Principal.WindowsIdentity]::GetCurrent().Name,'S-1-5-18','S-1-5-32-544')){
 $principal=if($identity.StartsWith('S-1-')){[Security.Principal.SecurityIdentifier]::new($identity)}else{[Security.Principal.NTAccount]::new($identity)}
 $acl.AddAccessRule([Security.AccessControl.FileSystemAccessRule]::new($principal,'FullControl','Allow'))
}
Set-Acl -LiteralPath $ConfigFile -AclObject $acl
Write-Output "Credenciales creadas en $ConfigFile. La contraseña no se imprime ni se guarda en el repositorio."
