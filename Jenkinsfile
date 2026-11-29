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
        
        stage('SonarQube Analysis') {
            steps {
                withCredentials([string(credentialsId: 'sonar-token', variable: 'SONAR_TOKEN')]) {
                    sh '''
                      mvn -B org.sonarsource.scanner.maven:sonar-maven-plugin:5.3.0.6276:sonar \
                        -Dsonar.projectKey=task-manager \
                        -Dsonar.projectName=task-manager \
                        -Dsonar.host.url=http://sonarqube:9000 \
                        -Dsonar.token=$SONAR_TOKEN \
                        -Dsonar.qualitygate.wait=true
                    '''
                }
            }
        }

        stage('Docker Build') {
            steps {
                sh 'docker build --provenance=false -t $IMAGE_NAME:$IMAGE_TAG -t $IMAGE_NAME:latest .'
            }
        }

        stage('Trivy Scan') {
            options {
                timeout(time: 15, unit: 'MINUTES')
            }
            steps {
                // 1) Rapport complet HIGH + CRITICAL de l'image courante, sans exception (ne bloque pas)
                sh '''
                  docker rm -f trivy-report trivy-gate 2>/dev/null || true
                  docker create --name trivy-report \
                    -v /var/run/docker.sock:/var/run/docker.sock \
                    -v trivy-cache:/root/.cache/ \
                    aquasec/trivy:latest image \
                    --skip-db-update --skip-java-db-update --timeout 10m \
                    --scanners vuln --severity HIGH,CRITICAL \
                    --exit-code 0 $IMAGE_NAME:$IMAGE_TAG
                  docker start -a trivy-report > trivy-report.txt
                  docker rm trivy-report
                '''
                // 2) Politique : echec si CRITICAL hors exceptions documentees (.trivyignore)
                sh '''
                  docker create --name trivy-gate \
                    -v /var/run/docker.sock:/var/run/docker.sock \
                    -v trivy-cache:/root/.cache/ \
                    aquasec/trivy:latest image \
                    --skip-db-update --skip-java-db-update --timeout 10m \
                    --scanners vuln --severity CRITICAL \
                    --ignorefile /tmp/.trivyignore \
                    --exit-code 1 --quiet $IMAGE_NAME:$IMAGE_TAG
                  docker cp .trivyignore trivy-gate:/tmp/.trivyignore
                  docker start -a trivy-gate
                  docker rm trivy-gate
                '''
            }
            post {
                always {
                    archiveArtifacts artifacts: 'trivy-report.txt', allowEmptyArchive: true
                }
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