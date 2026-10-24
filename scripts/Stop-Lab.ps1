param([Parameter(Mandatory=$true)][ValidateSet('Tomcat','Jenkins')][string]$Service)
$ErrorActionPreference='Stop'
$marker=if($Service -eq 'Tomcat'){'-Dcatalina.base=C:/xampp/isam-lab/tomcat9'}else{'-DJENKINS_HOME=C:/xampp/isam-lab/jenkins-home'}
$processes=Get-CimInstance Win32_Process | Where-Object {$_.Name -in @('java.exe','javaw.exe') -and $_.CommandLine -like "*$marker*"}
foreach($process in $processes){Stop-Process -Id $process.ProcessId;Write-Output "$Service detenido: PID $($process.ProcessId)"}
