param([string]$BaseUrl='http://localhost:8080/CRUD',[PSCredential]$Credential)
$ErrorActionPreference='Stop'
if(!$Credential){$Credential=Get-Credential -Message 'Cuenta ADMIN del CRUD para prueba HTTP contra MySQL'}
$session=New-Object Microsoft.PowerShell.Commands.WebRequestSession
$created=@()
function Read-Token($html){$m=[regex]::Match($html,'name="csrfToken" value="([^"]+)"');if(!$m.Success){throw 'No se encontró token CSRF'};return $m.Groups[1].Value}
function Get-Id($html,$marker){
 foreach($row in [regex]::Matches($html,'(?s)<tr>.*?</tr>')){
  if($row.Value.Contains($marker)){$m=[regex]::Match($row.Value,'<td>\s*(\d+)\s*</td>');if($m.Success){return [int]$m.Groups[1].Value}}
 }
 throw "No se encontró el registro de prueba $marker"
}
function Save($module,$fields){
 $fields['csrfToken']=$script:token
 $result=Invoke-WebRequest -Uri "$BaseUrl/$module" -Method Post -Body $fields -WebSession $session -UseBasicParsing
 if($result.StatusCode -ne 200){throw 'La redirección de guardado no terminó correctamente'}
 return $result.Content
}
try{
 $login=Invoke-WebRequest -Uri "$BaseUrl/login" -WebSession $session -UseBasicParsing
 $loginResult=Invoke-WebRequest -Uri "$BaseUrl/login" -Method Post -Body @{username=$Credential.UserName;password=$Credential.GetNetworkCredential().Password;csrfToken=(Read-Token $login.Content)} -WebSession $session -UseBasicParsing
 if($loginResult.Content -notmatch 'ADMIN'){throw 'La prueba necesita una cuenta ADMIN'}
 $script:token=Read-Token $loginResult.Content
 $tag=[Guid]::NewGuid().ToString('N').Substring(0,10)
 $profName="Smoke-Profesor-$tag";$studentCode="SMK-$tag";$courseName="Smoke-Curso-$tag"
 $prof=@{nombre=$profName;apellido='Prueba';edad='35';dni="$(Get-Random -Minimum 80000000 -Maximum 89999999)";correo='smoke-prof@example.test';especialidad='Prueba temporal';sueldo='1000.00'}
 $profId=Get-Id (Save 'profesores' $prof) $profName;$created+=@{module='profesores';id=$profId}
 $course=@{nombre_curso=$courseName;creditos='3';id_profesor="$profId"}
 $courseId=Get-Id (Save 'cursos' $course) $courseName;$created+=@{module='cursos';id=$courseId}
 $student=@{nombre="Smoke-Alumno-$tag";apellido='Prueba';edad='20';dni="$(Get-Random -Minimum 90000000 -Maximum 98999999)";correo='smoke-student@example.test';cod_alumno=$studentCode;carrera='Prueba temporal'}
 $studentId=Get-Id (Save 'alumnos' $student) $studentCode;$created+=@{module='alumnos';id=$studentId}
 $enrollment=@{id_alumno="$studentId";id_curso="$courseId";periodo='2026-2';estado='ACTIVA'}
 $enrollmentId=Get-Id (Save 'matriculas' $enrollment) $courseName;$created+=@{module='matriculas';id=$enrollmentId}
 $prof['id_profesor']="$profId";$prof['especialidad']='Prueba editada';$null=Save 'profesores' $prof
 $course['id_curso']="$courseId";$course['creditos']='4';$null=Save 'cursos' $course
 $student['id_alumno']="$studentId";$student['carrera']='Prueba editada';$null=Save 'alumnos' $student
 $enrollment['id_matricula']="$enrollmentId";$enrollment['estado']='FINALIZADA';$null=Save 'matriculas' $enrollment
 foreach($pair in @(@('profesores','Prueba editada'),@('cursos',$courseName),@('alumnos',$studentCode),@('matriculas','FINALIZADA'))){
  $html=(Invoke-WebRequest -Uri "$BaseUrl/$($pair[0])" -WebSession $session -UseBasicParsing).Content
  if(!$html.Contains($pair[1])){throw "No se verificó $($pair[0])"}
 }
 Write-Output 'HTTP + MySQL: altas, consultas y edición de los cuatro módulos verificadas.'
}finally{
 # Sólo se eliminan IDs obtenidos de los registros creados en esta ejecución.
 for($i=$created.Count-1;$i -ge 0;$i--){
  $entry=$created[$i]
  $null=Save $entry.module @{accion='eliminar';id="$($entry.id)"}
 }
 if($created.Count -gt 0){Write-Output "Se eliminaron únicamente $($created.Count) registros temporales de la prueba."}
 if($script:token){$null=Invoke-WebRequest -Uri "$BaseUrl/logout" -Method Post -Body @{csrfToken=$script:token} -WebSession $session -UseBasicParsing}
}
