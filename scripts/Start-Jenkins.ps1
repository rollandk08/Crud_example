param(
 [string]$JavaHome='C:/xampp/devtools/jdk-21.0.12.1+1',
 [string]$War='C:/xampp/devtools/jenkins.war',
 [string]$JenkinsHome='C:/xampp/isam-lab/jenkins-home',
 [int]$Port=8081
)
$ErrorActionPreference='Stop'
if (!(Test-Path -LiteralPath "$JavaHome/bin/java.exe") -or !(Test-Path -LiteralPath $War)) {throw 'Se requieren JDK 21 y jenkins.war; vea docs/JENKINS.md'}
$running=Get-CimInstance Win32_Process | Where-Object {$_.Name -in @('java.exe','javaw.exe') -and $_.CommandLine -like "*-DJENKINS_HOME=$JenkinsHome*"}
if ($running) {Write-Output "Jenkins ya está activo, PID $($running.ProcessId)";return}
$requested=$Port
while ((Get-NetTCPConnection -State Listen -LocalPort $Port -ErrorAction SilentlyContinue) -or $Port -eq 8080) {$Port++;if($Port -gt $requested+20){throw 'No hay puerto libre'}}
New-Item -ItemType Directory -Force $JenkinsHome,"$JenkinsHome/logs" | Out-Null
$javaArgs=@("`"-DJENKINS_HOME=$JenkinsHome`"",'-jar',"`"$War`"",'--httpListenAddress=127.0.0.1',"--httpPort=$Port")
$process=Start-Process -FilePath "$JavaHome/bin/java.exe" -ArgumentList $javaArgs -WindowStyle Hidden -RedirectStandardOutput "$JenkinsHome/logs/console-out.log" -RedirectStandardError "$JenkinsHome/logs/console-err.log" -PassThru
Set-Content -LiteralPath "$JenkinsHome/port.txt" -Value $Port
Write-Output "Jenkins PID $($process.Id): http://localhost:$Port/ (solicitado $requested)"
if (Test-Path -LiteralPath 'C:/xampp/secure/jenkins-access.json') {Write-Output 'Acceso del laboratorio: C:/xampp/secure/jenkins-access.json'}
else {Write-Output "Desbloqueo inicial: $JenkinsHome/secrets/initialAdminPassword"}
