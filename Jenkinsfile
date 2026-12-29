pipeline {
    agent any

    triggers {
        pollSCM('H/5 * * * *')
    }

    environment {
        DOCKER_IMAGE = 'medowars1/devops:latest'
        KIND = '/usr/local/bin/kind'
        KUBECTL = '/usr/local/bin/kubectl'
        KUBECONFIG = '/var/lib/jenkins/.kube/config'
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

        stage('Deploy to Kubernetes') {
            steps {
                sh '''
                    set -eu

                    if [ "$("$KUBECTL" config current-context)" != "kind-devops" ]; then
                        echo "Expected Kubernetes context kind-devops." >&2
                        exit 1
                    fi

                    if ! "$KIND" get clusters | grep -Fxq devops; then
                        echo "The kind cluster devops is not running." >&2
                        exit 1
                    fi

                    "$KIND" load docker-image "$DOCKER_IMAGE" --name devops
                    "$KUBECTL" apply -f k8s-app/namespace.yaml
                    "$KUBECTL" apply -k k8s-app/backend
                    "$KUBECTL" rollout restart deployment/spring-backend -n devops
                    "$KUBECTL" rollout status deployment/spring-backend -n devops --timeout=180s

                    curl --fail --silent --show-error --retry 30 --retry-delay 5 \
                        --retry-connrefused --max-time 10 \
                        http://localhost:30081/entreprise/all
                '''
            }
        }
    }
}
