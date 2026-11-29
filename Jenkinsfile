pipeline {
    agent any

    environment {
        DOCKERHUB_USER = 'eyasaanouni'
        IMAGE_NAME     = "${DOCKERHUB_USER}/task-manager"
        IMAGE_TAG      = "${BUILD_NUMBER}"
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Build & Tests') {
            steps {
                sh 'mvn -B clean verify'
            }
            post {
                always {
                    junit 'target/surefire-reports/*.xml'
                }
            }
        }

        stage('Docker Build') {
            steps {
                sh 'docker build --provenance=false -t $IMAGE_NAME:$IMAGE_TAG -t $IMAGE_NAME:latest .'
            }
        }

        stage('Docker Push') {
            steps {
                withCredentials([usernamePassword(credentialsId: 'dockerhub',
                                                  usernameVariable: 'DH_USER',
                                                  passwordVariable: 'DH_PASS')]) {
                    sh 'echo "$DH_PASS" | docker login -u "$DH_USER" --password-stdin'
                    retry(5) {
                        sh 'docker push $IMAGE_NAME:$IMAGE_TAG'
                    }
                    retry(5) {
                        sh 'docker push $IMAGE_NAME:latest'
                    }
                }
            }
        }
    }

    post {
        always {
            sh 'docker logout || true'
        }
    }
}
        stage('Trivy Scan') {
            steps {
                // Rapport complet HIGH + CRITICAL (ne bloque pas)
                sh '''
                  docker run --rm \
                    -v /var/run/docker.sock:/var/run/docker.sock \
                    -v trivy-cache:/root/.cache/ \
                    aquasec/trivy:latest image \
                    --scanners vuln --severity HIGH,CRITICAL \
                    --exit-code 0 $IMAGE_NAME:$IMAGE_TAG > trivy-report.txt
                '''
                // Politique : le pipeline echoue si une vulnerabilite CRITICAL est trouvee
                sh '''
                  docker run --rm \
                    -v /var/run/docker.sock:/var/run/docker.sock \
                    -v trivy-cache:/root/.cache/ \
                    aquasec/trivy:latest image \
                    --scanners vuln --severity CRITICAL \
                    --exit-code 1 --quiet $IMAGE_NAME:$IMAGE_TAG
                '''
            }
            post {
                always {
                    archiveArtifacts artifacts: 'trivy-report.txt', allowEmptyArchive: true
                }
            }
        }