pipeline {
    agent { label 'windows' }
    tools { jdk 'JDK17' }
    options {
        skipDefaultCheckout(true)
        disableConcurrentBuilds()
        buildDiscarder(logRotator(numToKeepStr: '10', artifactNumToKeepStr: '5'))
        timeout(time: 20, unit: 'MINUTES')
    }
    parameters {
        string(name: 'LOCAL_SOURCE', defaultValue: 'C:/xampp/tomcat/webapps/CRUD', description: 'Laboratorio local sin Git. Dejar vacío al usar Pipeline desde SCM/GitHub.')
        booleanParam(name: 'SIMULAR_FALLO', defaultValue: false, description: 'Provoca una prueba roja para el laboratorio ISAM. Desmarcar para corregir.') }
    stages {
        stage('Checkout') {
            steps {
                script {
                    if (params.LOCAL_SOURCE?.trim()) {
                        powershell '''
                            $ErrorActionPreference='Stop'
                            $source=(Resolve-Path -LiteralPath $env:LOCAL_SOURCE).Path
                            if ($source -eq $env:WORKSPACE) { throw 'Origen y workspace deben ser distintos' }
                            foreach ($folder in @('src','.mvn','sql','docs','scripts')) {
                                $target=Join-Path $env:WORKSPACE $folder
                                New-Item -ItemType Directory -Force $target | Out-Null
                                Copy-Item -Path (Join-Path $source "$folder/*") -Destination $target -Recurse -Force
                            }
                            foreach ($file in @('pom.xml','mvnw','mvnw.cmd','Jenkinsfile','README.md','.gitignore')) {
                                Copy-Item -LiteralPath (Join-Path $source $file) -Destination $env:WORKSPACE -Force
                            }
                        '''
                    } else { checkout scm }
                }
            }
        }
        stage('Compilación Maven') { steps { bat 'call mvnw.cmd -B -ntp clean test-compile' } }
        stage('Pruebas unitarias') {
            steps { bat "call mvnw.cmd -B -ntp test -Dlab.fail=${params.SIMULAR_FALLO}" }
        }
        stage('Empaquetado WAR') { steps { bat 'call mvnw.cmd -B -ntp package -DskipUnitTests=true' } }
        stage('Pruebas de integración') {
            steps { bat 'call mvnw.cmd -B -ntp failsafe:integration-test failsafe:verify' }
        }
    }
    post {
        always {
            junit testResults: 'target/surefire-reports/TEST-*.xml,target/failsafe-reports/TEST-*.xml', allowEmptyResults: true
        }
        success { archiveArtifacts artifacts: 'target/*.war', fingerprint: true, onlyIfSuccessful: true }
    }
}
