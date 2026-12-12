pipeline {
    agent any

    options {
        timeout(time: 10, unit: 'MINUTES')
        buildDiscarder(logRotator(numToKeepStr: '10'))
    }

    triggers {
        pollSCM('H/5 * * * *')
    }

    environment {
        LANG      = 'C.UTF-8'
        JAR       = 'build/CourseAutomobile.jar'
        MAIN      = 'Main'
        IMAGE     = 'course-automobile'
        CONTENEUR = 'course-automobile'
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
                sh 'sh test.sh'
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

        stage('Image Docker') {
            steps {
                sh 'docker build -t $IMAGE:$BUILD_NUMBER -t $IMAGE:latest .'
            }
        }

        stage('Déploiement') {
            steps {
                sh 'docker rm -f $CONTENEUR || true'
                sh 'docker run --name $CONTENEUR $IMAGE:$BUILD_NUMBER'
            }
        }

        stage('Vérification') {
            steps {
                sh 'docker ps -a --filter name=$CONTENEUR'
                sh 'docker logs $CONTENEUR | grep "CLASSEMENT FINAL"'
                sh 'test "$(docker inspect --format "{{.State.ExitCode}}" $CONTENEUR)" = "0"'
            }
        }
    }

    post {
        success { echo "Build ${env.BUILD_NUMBER} réussi : image ${env.IMAGE}:${env.BUILD_NUMBER} déployée" }
        failure { echo 'Build en échec : lire la Console Output' }
        always  { cleanWs() }
    }
}
