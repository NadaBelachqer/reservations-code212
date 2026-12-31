
pipeline {
    agent none

    options {
        skipDefaultCheckout()
        timestamps()
    }

    environment {
        IMAGE_JAVA17 = 'maven:3.10.3-eclipse-temurin-17-noble'
        IMAGE_JAVA21 = 'maven:3.10.3-eclipse-temurin-21-noble'
        DEPLOY_PORT = '18080'
    }

    stages {

        stage('Tests paralleles Java 17 et Java 21') {
            parallel {

                stage('Tests Java 17') {
                    agent { label 'linux && docker' }

                    steps {
                        deleteDir()
                        checkout scm

                        sh '''
                            echo "Commit teste :"
                            git rev-parse HEAD

                            docker run --rm \
                              --user "$(id -u):$(id -g)" \
                              -v "$PWD:/workspace" \
                              -w /workspace \
                              "$IMAGE_JAVA17" \
                              sh -c 'java -version && mvn -version && mvn -B clean verify'
                        '''
                    }

                    post {
                        always {
                            junit(
                                allowEmptyResults: true,
                                testResults: 'target/surefire-reports/TEST-*.xml'
                            )
                        }

                        success {
                            recordCoverage(
                                tools: [[
                                    parser: 'JACOCO',
                                    pattern: 'target/site/jacoco/jacoco.xml'
                                ]]
                            )
                        }
                    }
                }

                stage('Tests Java 21') {
                    agent { label 'linux && docker' }

                    steps {
                        deleteDir()
                        checkout scm

                        sh '''
                            echo "Commit teste :"
                            git rev-parse HEAD

                            docker run --rm \
                              --user "$(id -u):$(id -g)" \
                              -v "$PWD:/workspace" \
                              -w /workspace \
                              "$IMAGE_JAVA21" \
                              sh -c 'java -version && mvn -version && mvn -B clean verify'
                        '''
                    }

                    post {
                        always {
                            junit(
                                allowEmptyResults: true,
                                testResults: 'target/surefire-reports/TEST-*.xml'
                            )
                        }
                    }
                }
            }
        }

        stage('Tests sequentiels Java 17 puis Java 21') {
            agent { label 'linux && docker' }

            steps {
                deleteDir()
                checkout scm

                sh '''
                    echo "Commit utilise :"
                    git rev-parse HEAD

                    TOTAL_START=$(date +%s)

                    echo "========== JAVA 17 =========="
                    START17=$(date +%s)

                    docker run --rm \
                      --user "$(id -u):$(id -g)" \
                      -v "$PWD:/workspace" \
                      -w /workspace \
                      "$IMAGE_JAVA17" \
                      sh -c 'mvn -B clean verify'

                    END17=$(date +%s)
                    echo "Duree Java 17 : $((END17-START17)) secondes"

                    echo "========== JAVA 21 =========="
                    START21=$(date +%s)

                    docker run --rm \
                      --user "$(id -u):$(id -g)" \
                      -v "$PWD:/workspace" \
                      -w /workspace \
                      "$IMAGE_JAVA21" \
                      sh -c 'mvn -B clean verify'

                    END21=$(date +%s)
                    echo "Duree Java 21 : $((END21-START21)) secondes"

                    TOTAL_END=$(date +%s)
                    echo "Duree totale : $((TOTAL_END-TOTAL_START)) secondes"
                '''
            }
        }

        stage('Qualite et archivage du JAR') {
            when {
                branch 'main'
            }

            agent { label 'linux && docker' }

            steps {
                deleteDir()
                checkout scm

                script {
                    env.TP6_COMMIT = sh(
                        script: 'git rev-parse HEAD',
                        returnStdout: true
                    ).trim()

                    echo "Job : ${env.JOB_NAME}"
                    echo "Build : ${env.BUILD_NUMBER}"
                    echo "Commit : ${env.TP6_COMMIT}"
                }

                withSonarQubeEnv('SonarLocal') {
                    sh '''
                        docker run --rm \
                          --user "$(id -u):$(id -g)" \
                          -v "$PWD:/workspace" \
                          -w /workspace \
                          -e SONAR_HOST_URL="http://host.docker.internal:9000" \
                          -e SONAR_TOKEN="$SONAR_AUTH_TOKEN" \
                          "$IMAGE_JAVA17" \
                          sh -c 'mvn -B clean verify org.sonarsource.scanner.maven:sonar-maven-plugin:5.1.0.4751:sonar \
                            -Dsonar.projectKey=reservations \
                            -Dsonar.projectName=reservations \
                            -Dsonar.coverage.jacoco.xmlReportPaths=target/site/jacoco/jacoco.xml'
                    '''
                }

                timeout(time: 5, unit: 'MINUTES') {
                    waitForQualityGate abortPipeline: true
                }

                echo 'Quality Gate accepte.'

                sh '''
                    test -f target/reservations-1.0.0.jar

                    sha256sum target/reservations-1.0.0.jar \
                      > target/reservations-1.0.0.jar.sha256

                    echo "Empreinte SHA-256 du JAR :"
                    cat target/reservations-1.0.0.jar.sha256
                '''

                archiveArtifacts(
                    artifacts: 'target/reservations-1.0.0.jar,target/reservations-1.0.0.jar.sha256',
                    fingerprint: true
                )

                stash(
                    name: 'jar-valide',
                    includes: 'target/reservations-1.0.0.jar,target/reservations-1.0.0.jar.sha256'
                )

                echo 'JAR valide archive et empreinte enregistree.'
            }
        }

        stage('Approbation humaine') {
            when {
                beforeInput true
                branch 'main'
            }

            steps {
                timeout(time: 2, unit: 'MINUTES') {
                    input(
                        message: 'Autorisez-vous la promotion du JAR valide vers le serveur de demonstration ?',
                        ok: 'Approuver le deploiement',
                        submitter: 'admin',
                        submitterParameter: 'APPROVER'
                    )
                }

                echo 'Approbation humaine recue.'
            }
        }

        stage('Deploiement sur agent Linux') {
            when {
                branch 'main'
            }

            agent { label 'linux && docker' }

            steps {
                deleteDir()
                unstash 'jar-valide'

                script {
                    def containerName = "reservations-tp6-${env.BUILD_NUMBER}"

                    try {
                        sh '''
                            echo "Verification de l'integrite du JAR :"
                            sha256sum -c target/reservations-1.0.0.jar.sha256
                        '''

                        sh """
                            docker rm -f ${containerName} >/dev/null 2>&1 || true

                            docker run -d \
                              --name ${containerName} \
                              -p ${DEPLOY_PORT}:${DEPLOY_PORT} \
                              -v "\$WORKSPACE/target/reservations-1.0.0.jar:/app/reservations.jar:ro" \
                              eclipse-temurin:21-jre \
                              java -jar /app/reservations.jar ${DEPLOY_PORT}
                        """

                        sh '''
                            echo "Attente du demarrage de l'application..."

                            SUCCESS=0

                            for i in $(seq 1 20); do
                                CODE=$(curl -sS \
                                  -o /tmp/reservations-health.txt \
                                  -w '%{http_code}' \
                                  http://127.0.0.1:${DEPLOY_PORT}/health) || CODE=000

                                BODY=$(cat /tmp/reservations-health.txt 2>/dev/null || true)

                                echo "Tentative $i : HTTP $CODE, body=$BODY"

                                if [ "$CODE" = "200" ] && [ "$BODY" = "ok" ]; then
                                    SUCCESS=1
                                    break
                                fi

                                sleep 2
                            done

                            if [ "$SUCCESS" -ne 1 ]; then
                                echo "Echec du health check."
                                exit 1
                            fi

                            echo "SUCCESS : HTTP 200 et body ok."
                        '''

                        echo "Application validee sur le port ${DEPLOY_PORT}."

                    } finally {
                        sh """
                            docker rm -f ${containerName} >/dev/null 2>&1 || true
                            echo "Nettoyage du conteneur termine."
                        """
                    }
                }
            }
        }
    }

    post {
        success {
            echo 'TP6 : pipeline termine avec succes.'
        }

        failure {
            echo 'TP6 : pipeline en echec ou approbation refusee/expiree.'
        }

        always {
            echo "Job : ${env.JOB_NAME}"
            echo "Build : ${env.BUILD_NUMBER}"
            echo 'Fin du pipeline.'
        }
    }
}
