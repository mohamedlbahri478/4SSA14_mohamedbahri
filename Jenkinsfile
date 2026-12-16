// =====================================================================
// Projet DevOps ESPRIT - Bahri Mohamed - gestion des produits
// Git -> Maven (clean, compile, tests, install/package) -> SonarQube
//     -> Docker (images Spring + Angular) -> [Docker Hub] -> deploiement docker compose (MySQL, Grafana)
// =====================================================================
pipeline {
    agent any

    tools {
        maven 'M2_HOME'    // Maven deja configure dans Jenkins (Tools), Java 21 du systeme
    }

    parameters {
        booleanParam(name: 'PUSH_DOCKERHUB', defaultValue: false,
                     description: 'Pousser les images sur Docker Hub (credential Jenkins "dockerhub")')
    }

    options {
        timeout(time: 40, unit: 'MINUTES')
        buildDiscarder(logRotator(numToKeepStr: '10'))
        disableConcurrentBuilds()
    }

    environment {
        CLASSE         = 'classe'          // A REMPLACER par ta classe en minuscules, ex: 5sim1
        DOCKERHUB_USER = 'mohamedbahri'    // compte Docker Hub (credential Jenkins "dockerhub")
        IMAGE_BACK     = "${DOCKERHUB_USER}/bahrimohamed_${CLASSE}_gestionproduits"
        IMAGE_FRONT    = "${DOCKERHUB_USER}/bahrimohamed_${CLASSE}_gestionproduits-front"
        TAG            = "${BUILD_NUMBER}"
    }

    stages {
        stage('Checkout Git') {
            steps {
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
                    withSonarQubeEnv('SonarQube') {
                        sh 'mvn -B sonar:sonar -Dsonar.projectKey=gestion-produits -Dsonar.host.url=$SONAR_HOST_URL'
                    }
                }
            }
        }

        stage('Quality Gate') {
            steps {
                timeout(time: 5, unit: 'MINUTES') {
                    script {
                        def qg = waitForQualityGate()
                        echo "Statut du Quality Gate : ${qg.status}"
                    }
                }
                withSonarQubeEnv('SonarQube') {
                    sh 'curl -s -u "$SONAR_AUTH_TOKEN:" "$SONAR_HOST_URL/api/measures/component?component=gestion-produits&metricKeys=bugs,vulnerabilities,code_smells,coverage"; echo'
                }
            }
        }

        stage('Maven Install / Package') {
            steps {
                dir('backend') { sh 'mvn -B install -DskipTests' }
            }
            post {
                success {
                    archiveArtifacts artifacts: 'backend/target/*.jar', fingerprint: true
                }
            }
        }

        stage('Build Image Backend (Spring)') {
            steps {
                sh 'docker build -t ${IMAGE_BACK}:${TAG} -t ${IMAGE_BACK}:latest ./backend'
            }
        }

        stage('Build Image Frontend (Angular)') {
            steps {
                sh 'docker build -t ${IMAGE_FRONT}:${TAG} -t ${IMAGE_FRONT}:latest ./frontend'
            }
        }

        stage('Push DockerHub') {
            when { expression { return params.PUSH_DOCKERHUB } }
            steps {
                withCredentials([usernamePassword(credentialsId: 'dockerhub',
                                                  usernameVariable: 'DH_USER',
                                                  passwordVariable: 'DH_PASS')]) {
                    sh '''
                        echo "$DH_PASS" | docker login -u "$DH_USER" --password-stdin
                        docker push ${IMAGE_BACK}:${TAG}
                        docker push ${IMAGE_BACK}:latest
                        docker push ${IMAGE_FRONT}:${TAG}
                        docker push ${IMAGE_FRONT}:latest
                        docker logout
                    '''
                }
            }
        }

        stage('Deploiement (docker compose)') {
            steps {
                sh '''
                    export CLASSE=${CLASSE} DOCKERHUB_USER=${DOCKERHUB_USER} TAG=${TAG}
                    docker compose -p projet-devops up -d --no-build
                    docker compose -p projet-devops ps
                '''
            }
        }
    }

    post {
        success {
            echo "Pipeline OK : ${IMAGE_BACK}:${TAG} et ${IMAGE_FRONT}:${TAG} construites et deployees"
        }
        failure {
            echo 'Pipeline en echec : consulter les logs du stage en rouge'
        }
    }
}
