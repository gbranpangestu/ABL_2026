
pipeline {
    agent any

    stages {

        stage('Checkout') {
            steps {
                checkout scm
                echo 'Repository GitHub berhasil diambil.'
            }
        }

        stage('Verify Repository') {
            steps {
                echo 'Memeriksa struktur project...'

                sh '''
                    echo "Memeriksa folder microservices..."

                    test -d auth
                    test -d produk
                    test -d pelanggan
                    test -d order
                    test -d order-query
                    test -d gateway
                    test -d eureka
                    test -d producer
                    test -d consumer
                    test -d email

                    echo "Struktur project berhasil diperiksa."
                '''
            }
        }

        stage('Validate Docker Compose') {
            steps {
                echo 'Memeriksa konfigurasi Docker Compose...'

                sh '''
                    docker --version
                    docker compose version

                    docker compose -f docker-compose.yml config -q

                    echo "Konfigurasi Docker Compose valid."
                '''
            }
        }
    }

    post {
        success {
            echo 'PIPELINE BERHASIL!'
        }

        failure {
            echo 'PIPELINE GAGAL! Periksa console output.'
        }
    }
}
