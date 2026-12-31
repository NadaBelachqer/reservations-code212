pipeline {
    agent none

    options {
        skipDefaultCheckout()
    }

    environment {
        IMAGE_JAVA17 = 'maven:3.10.3-eclipse-temurin-17-noble'
        IMAGE_JAVA21 = 'maven:3.10.3-eclipse-temurin-21-noble'
    }

    stages {

        stage('Tests paralleles Java 17 et Java 21') {
            parallel {

                stage('Tests Java 17') {
                    agent { label 'linux && docker' }

                    steps {
                        deleteDir()
                        sh 'git clone --branch main https://github.com/NadaBelachqer/reservations-code212.git .'

                        script {
                            def commit17 = sh(
                                script: 'git rev-parse HEAD',
                                returnStdout: true
                            ).trim()

                            echo "Commit Java 17 : ${commit17}"
                        }

                        sh '''
                            docker run --rm \
                              --user "$(id -u):$(id -g)" \
                              -v "$PWD:/workspace" \
                              -w /workspace \
                              "$IMAGE_JAVA17" \
                              sh -c 'id && java -version && mvn -version && mvn -B clean verify'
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
                                ]],
                                qualityGates: [
                                    [threshold: 40.0, metric: 'LINE',
                                     baseline: 'PROJECT', criticality: 'UNSTABLE'],
                                    [threshold: 60.0, metric: 'BRANCH',
                                     baseline: 'PROJECT', criticality: 'UNSTABLE']
                                ]
                            )
                        }
                    }
                }

                stage('Tests Java 21') {
                    agent { label 'linux && docker' }

                    steps {
                        deleteDir()
                        sh 'git clone --branch main https://github.com/NadaBelachqer/reservations-code212.git .'


                        script {
                            def commit21 = sh(
                                script: 'git rev-parse HEAD',
                                returnStdout: true
                            ).trim()

                            echo "Commit Java 21 : ${commit21}"
                        }

                        sh '''
                            docker run --rm \
                              --user "$(id -u):$(id -g)" \
                              -v "$PWD:/workspace" \
                              -w /workspace \
                              "$IMAGE_JAVA21" \
                              sh -c 'id && java -version && mvn -version && mvn -B clean verify'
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


        stage('Tests séquentiels Java 17 puis Java 21') {
            agent { label 'linux && docker' }

            steps {
                deleteDir()

                sh '''
                    git clone --branch main https://github.com/NadaBelachqer/reservations-code212.git .
                    echo "Commit utilisé pour les tests séquentiels :"
                    git rev-parse HEAD
                '''

                sh '''
                    TOTAL_START=$(date +%s)

                    echo "========== TESTS JAVA 17 =========="
                    START17=$(date +%s)

                    docker run --rm \
                      --user "$(id -u):$(id -g)" \
                      -v "$PWD:/workspace" \
                      -w /workspace \
                      "$IMAGE_JAVA17" \
                      sh -c 'java -version && mvn -version && mvn -B clean verify'

                    END17=$(date +%s)
                    DURATION17=$((END17 - START17))
                    echo "DUREE JAVA 17 : ${DURATION17} secondes"

                    echo "========== TESTS JAVA 21 =========="
                    START21=$(date +%s)

                    docker run --rm \
                      --user "$(id -u):$(id -g)" \
                      -v "$PWD:/workspace" \
                      -w /workspace \
                      "$IMAGE_JAVA21" \
                      sh -c 'java -version && mvn -version && mvn -B clean verify'

                    END21=$(date +%s)
                    DURATION21=$((END21 - START21))

                    TOTAL_END=$(date +%s)
                    TOTAL_DURATION=$((TOTAL_END - TOTAL_START))

                    echo "=================================="
                    echo "DUREE JAVA 17 : ${DURATION17} secondes"
                    echo "DUREE JAVA 21 : ${DURATION21} secondes"
                    echo "DUREE TOTALE SEQUENTIELLE : ${TOTAL_DURATION} secondes"
                    echo "=================================="
                '''
            }
        }



        stage('Qualité') {
            when {
                expression {
                    env.BRANCH_NAME == null || env.BRANCH_NAME == 'main'
                }
            }

            agent { label 'linux && docker' }

            steps {
                deleteDir()

                sh 'git clone --branch main https://github.com/NadaBelachqer/reservations-code212.git .'

                withSonarQubeEnv('SonarLocal') {
                    sh '''
                        docker run --rm \
                        --user "$(id -u):$(id -g)" \
                        -v "$PWD:/workspace" \
                        -w /workspace \
                        -e SONAR_HOST_URL="http://host.docker.internal:9000" \
                        -e SONAR_TOKEN="$SONAR_AUTH_TOKEN" \
                        "$IMAGE_JAVA17" \
                        sh -c 'java -version && mvn -version && mvn -B clean verify org.sonarsource.scanner.maven:sonar-maven-plugin:5.1.0.4751:sonar \
                        -Dsonar.projectKey=reservations \
                        -Dsonar.projectName=reservations \
                        -Dsonar.coverage.jacoco.xmlReportPaths=target/site/jacoco/jacoco.xml'
                    '''
                }

                timeout(time: 5, unit: 'MINUTES') {
                    waitForQualityGate abortPipeline: true
                }

                echo 'Livraison de démonstration : Quality Gate accepté'
            }
        }

    }

    post {
        success {
            echo 'Pipeline TP5 terminé avec succès.'
        }
        failure {
            echo 'Échec du pipeline TP5. Consultez les logs.'
        }
        always {
            echo 'Fin du pipeline.'
        }
    }
}