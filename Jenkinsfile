pipeline {
    agent any

    environment {
        APP_NAME = 'devops'
        MYSQL_CONTAINER = 'mysql'
        DOCKER_NETWORK = 'spring-boot-net'
        DB_NAME = 'devops_db'
        DB_USER = 'devops'
        DB_PASSWORD = 'devops123'
        DOCKER_IMAGE = 'medowars1/devops:latest'
    }

    stages {

        stage('Git') {
            steps {
                echo 'Retrieving source code from GitHub'
                checkout scm
            }
        }

        stage('Build & Test Maven') {
            steps {
                sh 'mvn clean package'
            }
        }

        stage('Docker Build') {
            steps {
                sh 'docker build -t devops:latest .'
            }
        }

        stage('Docker Push') {
            steps {
                withCredentials([usernamePassword(
                    credentialsId: 'dockerhub-credentials',
                    usernameVariable: 'DOCKER_USER',
                    passwordVariable: 'DOCKER_TOKEN'
                )]) {
                    sh '''
                        echo "$DOCKER_TOKEN" | docker login -u "$DOCKER_USER" --password-stdin
                        docker tag devops:latest "$DOCKER_IMAGE"
                        docker push "$DOCKER_IMAGE"
                        docker logout
                    '''
                }
            }
        }

        stage('Deploy MySQL') {
            steps {
                sh '''
                    docker network inspect "$DOCKER_NETWORK" >/dev/null 2>&1 || \
                    docker network create "$DOCKER_NETWORK"

                    if ! docker inspect "$MYSQL_CONTAINER" >/dev/null 2>&1; then
                        docker run -d \
                            --name "$MYSQL_CONTAINER" \
                            --network "$DOCKER_NETWORK" \
                            --restart unless-stopped \
                            -e MYSQL_ROOT_PASSWORD=root123 \
                            -e MYSQL_DATABASE="$DB_NAME" \
                            -e MYSQL_USER="$DB_USER" \
                            -e MYSQL_PASSWORD="$DB_PASSWORD" \
                            -v mysql-data:/var/lib/mysql \
                            mysql:8.0
                    fi

                    until docker exec "$MYSQL_CONTAINER" \
                        mysqladmin ping -h localhost --silent; do
                        echo "Waiting for MySQL..."
                        sleep 3
                    done
                '''
            }
        }

        stage('Deploy Backend') {
            steps {
                sh '''
                    docker rm -f devops || true

                    docker pull "$DOCKER_IMAGE"

                    docker run -d \
                        --name devops \
                        --network "$DOCKER_NETWORK" \
                        --restart unless-stopped \
                        -p 8080:8080 \
                        -e SPRING_DATASOURCE_URL="jdbc:mysql://mysql:3306/$DB_NAME" \
                        -e SPRING_DATASOURCE_USERNAME="$DB_USER" \
                        -e SPRING_DATASOURCE_PASSWORD="$DB_PASSWORD" \
                        "$DOCKER_IMAGE"
                '''
            }
        }

        stage('Verify Deployment') {
            steps {
                sh '''
                    sleep 10
                    docker ps
                    docker logs --tail 50 devops
                    curl --fail http://localhost:8080/
                '''
            }
        }
    }
}
