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

        stage('Git Checkout') {
            steps {
                echo 'Retrieving source code from GitHub'
                checkout scm
            }
        }

        stage('Build Maven') {
            steps {
                sh 'mvn -B clean compile'
            }
        }

        stage('Tests Maven') {
            steps {
                sh 'mvn -B test'
            }
        }

        stage('SonarQube Analysis') {
            steps {
                withSonarQubeEnv('SonarQube') {
                    sh 'mvn -B sonar:sonar'
                }
            }
        }

        stage('Quality Gate') {
            steps {
                timeout(time: 5, unit: 'MINUTES') {
                    waitForQualityGate abortPipeline: true
                }
            }
        }

        stage('Package Maven') {
            steps {
                sh 'mvn -B package -DskipTests'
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
                    '''
                }
            }
        }

        stage('Deploy MySQL') {
            steps {
                sh '''
                    docker network inspect "$DOCKER_NETWORK" >/dev/null 2>&1 || \
                    docker network create "$DOCKER_NETWORK"

                    if docker inspect "$MYSQL_CONTAINER" >/dev/null 2>&1; then
                        if [ "$(docker inspect --format '{{.State.Running}}' "$MYSQL_CONTAINER")" != "true" ]; then
                            MYSQL_DATA_VOLUME=$(docker inspect --format '{{range .Mounts}}{{if eq .Destination "/var/lib/mysql"}}{{.Name}}{{end}}{{end}}' "$MYSQL_CONTAINER")
                            if [ -z "$MYSQL_DATA_VOLUME" ]; then
                                echo "Stopped MySQL container has no persistent data volume; refusing to recreate it."
                                docker logs --tail 100 "$MYSQL_CONTAINER"
                                exit 1
                            fi

                            docker rm "$MYSQL_CONTAINER"
                            docker run -d \
                                --name "$MYSQL_CONTAINER" \
                                --network "$DOCKER_NETWORK" \
                                --restart unless-stopped \
                                -e MYSQL_ROOT_PASSWORD=root123 \
                                -e MYSQL_DATABASE="$DB_NAME" \
                                -e MYSQL_USER="$DB_USER" \
                                -e MYSQL_PASSWORD="$DB_PASSWORD" \
                                -v "$MYSQL_DATA_VOLUME:/var/lib/mysql" \
                                mysql:8.0
                        fi
                    else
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

                    for attempt in $(seq 1 60); do
                        if docker exec "$MYSQL_CONTAINER" \
                            mysqladmin ping -h localhost --silent; then
                            echo "MySQL is ready."
                            exit 0
                        fi

                        if [ "$(docker inspect --format '{{.State.Running}}' "$MYSQL_CONTAINER")" != "true" ]; then
                            echo "MySQL container stopped during startup. Recent logs:"
                            docker logs --tail 100 "$MYSQL_CONTAINER"
                            exit 1
                        fi

                        echo "Waiting for MySQL..."
                        sleep 3
                    done

                    echo "MySQL did not become ready within 180 seconds. Recent logs:"
                    docker logs --tail 100 "$MYSQL_CONTAINER"
                    exit 1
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
                        -p 8081:8080 \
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
                    echo "Checking backend API..."

                    for i in $(seq 1 30); do
                        if curl --fail --silent http://localhost:8081/entreprise/all; then
                            echo ""
                            echo "Backend API is responding successfully."
                            exit 0
                        fi

                        echo "Waiting for backend... ($i/30)"
                        sleep 5
                    done

                    echo "Backend verification failed."
                    docker logs --tail 100 devops
                    exit 1
                '''
            }
        }
    }
}
