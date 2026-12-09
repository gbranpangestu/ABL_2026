pipeline {
    agent any

    options {
        // timestamps() dihapus sementara
    }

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
                    test -d gateway

                    echo "Struktur project berhasil diperiksa."
                '''
            }
        }

        stage('Validate Docker Compose') {
            steps {
                echo 'Memeriksa konfigurasi Docker Compose...'

                sh 'docker compose config -q'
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
