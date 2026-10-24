param([string]$Destination='C:/xampp/backups',[string]$Database='colegio',[string]$User='root',[string]$DefaultsExtraFile)
$ErrorActionPreference='Stop'
$root=Split-Path $PSScriptRoot -Parent
$backupPath=Join-Path $Destination ('CRUD-'+(Get-Date -Format 'yyyyMMdd-HHmmss'))
$rootFull=[IO.Path]::GetFullPath($root)
$backupFull=[IO.Path]::GetFullPath($backupPath)
if ($backupFull.StartsWith($rootFull+[IO.Path]::DirectorySeparatorChar,[StringComparison]::OrdinalIgnoreCase)) { throw 'El respaldo debe quedar fuera del proyecto' }
New-Item -ItemType Directory -Path $backupFull | Out-Null
Copy-Item -LiteralPath $root -Destination (Join-Path $backupFull 'project') -Recurse
$dumpArgs=@()
if ($DefaultsExtraFile) {$dumpArgs += "--defaults-extra-file=$((Resolve-Path -LiteralPath $DefaultsExtraFile).Path)"}
$dumpArgs += @("--user=$User",'--single-transaction','--routines','--events',"--result-file=$backupFull/$Database.sql",$Database)
& 'C:/xampp/mysql/bin/mysqldump.exe' @dumpArgs
if ($LASTEXITCODE -ne 0) {throw 'No se completó el respaldo de la base'}
Write-Output "Respaldo completo: $backupFull"
