// =====================================================================
// Projet DevOps ESPRIT - Bahri Mohamed
// Pipeline CI/CD : Git -> Maven (build + tests) -> SonarQube -> Docker (backend + frontend)
//                  -> Docker Hub -> Deploiement (docker compose)
// =====================================================================
pipeline {
    agent any

    tools {
        jdk 'JDK17'        // Administrer Jenkins > Tools > JDK installations
        maven 'MAVEN3'     // Administrer Jenkins > Tools > Maven installations
    }

    options {
        timeout(time: 30, unit: 'MINUTES')
        buildDiscarder(logRotator(numToKeepStr: '10'))
        disableConcurrentBuilds()
    }

    environment {
        CLASSE         = 'classe'                       // A REMPLACER par ta classe en minuscules, ex: 5sim1
        DOCKERHUB_USER = 'bahrimohamed'                 // A REMPLACER par ton identifiant Docker Hub
        IMAGE_BACK     = "${DOCKERHUB_USER}/bahrimohamed_${CLASSE}_gestionproduits"
        IMAGE_FRONT    = "${DOCKERHUB_USER}/bahrimohamed_${CLASSE}_gestionproduits-front"
        TAG            = "${BUILD_NUMBER}"
    }

    stages {
        stage('Checkout Git') {
            steps {
                // Le job "Pipeline script from SCM" recupere deja le depot ; on l'affiche pour la trace.
                checkout scm
                sh 'git log -1 --oneline'
            }
        }

        stage('Maven Clean') {
            steps {
                dir('backend') { sh 'mvn -B clean' }
            }
        }

        stage('Maven Compile') {
            steps {
                dir('backend') { sh 'mvn -B compile' }
            }
        }

        stage('Tests unitaires (JUnit + JaCoCo)') {
            steps {
                dir('backend') { sh 'mvn -B test' }
            }
            post {
                always {
                    junit 'backend/target/surefire-reports/*.xml'
                }
            }
        }

        stage('Analyse SonarQube') {
            steps {
                dir('backend') {
                    // "SonarQube" = nom du serveur dans Administrer Jenkins > System > SonarQube servers
                    withSonarQubeEnv('SonarQube') {
                        sh 'mvn -B sonar:sonar -Dsonar.projectKey=gestion-produits'
                    }
                }
            }
        }

        stage('Quality Gate') {
            steps {
                // Necessite un webhook SonarQube -> http://<jenkins>:8080/sonarqube-webhook/
                timeout(time: 5, unit: 'MINUTES') {
                    waitForQualityGate abortPipeline: false
                }
            }
        }

        stage('Maven Package / Install') {
            steps {
                dir('backend') { sh 'mvn -B install -DskipTests' }
            }
            post {
                success {
                    archiveArtifacts artifacts: 'backend/target/*.jar', fingerprint: true
                }
            }
        }

        stage('Build Image Backend') {
            steps {
                sh 'docker build -t ${IMAGE_BACK}:${TAG} -t ${IMAGE_BACK}:latest ./backend'
            }
        }

        stage('Build Image Frontend') {
            steps {
                // Build Angular + nginx en multi-stage : pas besoin de Node sur Jenkins
                sh 'docker build -t ${IMAGE_FRONT}:${TAG} -t ${IMAGE_FRONT}:latest ./frontend'
            }
        }

        stage('Push DockerHub') {
            steps {
                // Ne jamais mettre le mot de passe en clair : Jenkins Credentials (id = dockerhub-creds)
                withCredentials([usernamePassword(credentialsId: 'dockerhub-creds',
                                                  usernameVariable: 'DH_USER',
                                                  passwordVariable: 'DH_PASS')]) {
                    sh '''
                        echo "$DH_PASS" | docker login -u "$DH_USER" --password-stdin
                        docker push ${IMAGE_BACK}:${TAG}
                        docker push ${IMAGE_BACK}:latest
                        docker push ${IMAGE_FRONT}:${TAG}
                        docker push ${IMAGE_FRONT}:latest
                    '''
                }
            }
        }

        stage('Deploiement (docker compose)') {
            steps {
                sh '''
                    export CLASSE=${CLASSE} DOCKERHUB_USER=${DOCKERHUB_USER} TAG=${TAG}
                    docker compose up -d --no-build
                    docker compose ps
                '''
            }
        }
    }

    post {
        always {
            sh 'docker logout || true'
        }
        success {
            echo "Pipeline OK : ${IMAGE_BACK}:${TAG} et ${IMAGE_FRONT}:${TAG} livrees et deployees"
        }
        failure {
            echo 'Pipeline en echec : consulter les logs du stage en rouge'
        }
        // ===== Amelioration possible : notification email (plugin Email Extension) =====
        // always {
        //     emailext subject: "Jenkins - ${JOB_NAME} #${BUILD_NUMBER} : ${currentBuild.currentResult}",
        //              body: "Resultat : ${currentBuild.currentResult}\nDetails : ${BUILD_URL}",
        //              to: 'ton.email@esprit.tn'
        // }
    }
}
