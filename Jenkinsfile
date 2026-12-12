// Partie 3 – Pipeline CI/CD du projet Course automobile (pipeline déclaratif)
// Récupère le code sur GitHub (Checkout SCM), compile avec javac, lance les tests JUnit,
// puis crée et archive le jar (seulement si tous les tests passent).
pipeline {
    agent any

    options {
        timeout(time: 10, unit: 'MINUTES')
        buildDiscarder(logRotator(numToKeepStr: '10'))
    }

    triggers {
        pollSCM('H/5 * * * *')   // Jenkins interroge GitHub environ toutes les 5 min
    }

    environment {
        LANG = 'C.UTF-8'
        JAR  = 'build/CourseAutomobile.jar'
        MAIN = 'Main'
    }

    stages {
        stage('Compilation') {
            steps {
                sh 'mkdir -p build/classes'
                sh 'javac -encoding UTF-8 -d build/classes *.java'
            }
        }

        stage('Tests') {
            steps {
                sh 'sh test.sh'   // code de retour 1 si un test échoue -> pipeline en échec
            }
            post {
                always {
                    junit allowEmptyResults: true, testResults: 'build/test-results/*.xml'
                }
            }
        }

        stage('Package') {
            steps {
                sh 'jar --create --file $JAR --main-class $MAIN -C build/classes .'
                sh 'java -jar $JAR --auto'
            }
        }

        stage('Archivage') {
            steps {
                archiveArtifacts artifacts: 'build/*.jar', fingerprint: true
            }
        }
    }

    post {
        success { echo "Build ${env.BUILD_NUMBER} réussi" }
        failure { echo 'Build en échec : lire la Console Output' }
        always  { cleanWs() }
    }
}
