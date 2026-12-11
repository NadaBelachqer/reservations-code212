pipeline {
    agent any

    options {
        skipDefaultCheckout()
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Vérification Maven') {
            steps {
                sh 'mvn -B clean verify'
            }
           post {
               always {
                   junit allowEmptyResults: true, testResults: 'target/surefire-reports/TEST-*.xml'
               }
            success {
                recordCoverage(
                    tools: [[parser: 'JACOCO', pattern: 'target/site/jacoco/jacoco.xml']],
                    qualityGates: [
                        [threshold: 40.0, metric: 'LINE',   baseline: 'PROJECT', criticality: 'FAILURE'],
                        [threshold: 60.0, metric: 'BRANCH', baseline: 'PROJECT', criticality: 'FAILURE']
                    ]
                )
            }
           }
        }
    }
}