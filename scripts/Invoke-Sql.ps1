param(
 [Parameter(Mandatory=$true)][string]$SqlFile,
 [string]$Database = 'colegio',
 [string]$Mysql = 'C:/xampp/mysql/bin/mysql.exe',
 [string]$User = 'root',
 [string]$DefaultsExtraFile
)
$ErrorActionPreference='Stop'
$resolvedSql=(Resolve-Path -LiteralPath $SqlFile).Path
$mysqlArgs=@()
if ($DefaultsExtraFile) { $mysqlArgs += "--defaults-extra-file=$((Resolve-Path -LiteralPath $DefaultsExtraFile).Path)" }
$mysqlArgs += @('--default-character-set=utf8mb4', '--host=127.0.0.1', "--user=$User")
if ($Database) { $mysqlArgs += "--database=$Database" }
$OutputEncoding=[System.Text.UTF8Encoding]::new($false)
Get-Content -LiteralPath $resolvedSql -Raw -Encoding UTF8 | & $Mysql @mysqlArgs
if ($LASTEXITCODE -ne 0) { throw "SQL falló. Revise el error; no se fuerza la continuación." }
