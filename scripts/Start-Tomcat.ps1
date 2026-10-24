param(
 [string]$JavaHome='C:/xampp/devtools/jdk-17.0.20.1+1',
 [string]$TomcatHome='C:/xampp/devtools/apache-tomcat-9.0.123',
 [string]$BaseDir='C:/xampp/isam-lab/tomcat9',
 [string]$ConfigFile='C:/xampp/secure/colegio.properties',
 [int]$Port=8080
)
$ErrorActionPreference='Stop'
$root=Split-Path $PSScriptRoot -Parent
if (!(Test-Path -LiteralPath "$root/target/CRUD.war")) {throw 'Ejecute .\mvnw.cmd clean verify antes de desplegar'}
if (!(Test-Path -LiteralPath $ConfigFile)) {throw 'Prepare el archivo externo de credenciales. Vea README.md'}
foreach ($p in @($JavaHome,$TomcatHome,$BaseDir,$ConfigFile)) {if ($p.Contains('"')) {throw 'Ruta inválida'}}
if (!(Test-Path -LiteralPath "$TomcatHome/bin/bootstrap.jar")) {throw 'No se encontró Tomcat 9'}
$BaseDir=[IO.Path]::GetFullPath($BaseDir).Replace('\','/')
New-Item -ItemType Directory -Force $BaseDir,"$BaseDir/logs","$BaseDir/temp","$BaseDir/work","$BaseDir/webapps" | Out-Null
if (!(Test-Path -LiteralPath "$BaseDir/conf/server.xml")) {Copy-Item -LiteralPath "$TomcatHome/conf" -Destination "$BaseDir/conf" -Recurse}
[xml]$server=Get-Content -LiteralPath "$BaseDir/conf/server.xml"
$connector=$server.SelectSingleNode('//Connector[@protocol="HTTP/1.1"]')
$running=Get-CimInstance Win32_Process | Where-Object {$_.Name -in @('java.exe','javaw.exe') -and $_.CommandLine -like "*-Dcatalina.base=$BaseDir*"}
$pendingWar="$BaseDir/webapps/CRUD.war.pending"
Copy-Item -LiteralPath "$root/target/CRUD.war" -Destination $pendingWar -Force
Move-Item -LiteralPath $pendingWar -Destination "$BaseDir/webapps/CRUD.war" -Force
if ($running) {Write-Output "Tomcat ya activo; WAR actualizado: http://localhost:$($connector.port)/CRUD/";return}
$requested=$Port
while ((Get-NetTCPConnection -State Listen -LocalPort $Port -ErrorAction SilentlyContinue) -or $Port -eq 8081) {$Port++;if($Port -gt $requested+20){throw 'No hay puerto libre'}}
$connector.SetAttribute('port',"$Port");$connector.SetAttribute('address','127.0.0.1');$server.Server.SetAttribute('port','-1')
$server.Save("$BaseDir/conf/server.xml")
$javaArgs=@("`"-Dcatalina.home=$TomcatHome`"","`"-Dcatalina.base=$BaseDir`"","`"-Dapp.config=$ConfigFile`"","`"-Djava.io.tmpdir=$BaseDir/temp`"",'-Djava.util.logging.manager=org.apache.juli.ClassLoaderLogManager',"`"-Djava.util.logging.config.file=$BaseDir/conf/logging.properties`"",'-cp',"`"$TomcatHome/bin/bootstrap.jar;$TomcatHome/bin/tomcat-juli.jar`"",'org.apache.catalina.startup.Bootstrap','start')
$process=Start-Process -FilePath "$JavaHome/bin/java.exe" -ArgumentList $javaArgs -WindowStyle Hidden -RedirectStandardOutput "$BaseDir/logs/console-out.log" -RedirectStandardError "$BaseDir/logs/console-err.log" -PassThru
Write-Output "Tomcat PID $($process.Id): http://localhost:$Port/CRUD/ (solicitado $requested)"
