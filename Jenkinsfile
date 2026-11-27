pipeline {
    agent any

    tools {
        jdk 'JAVA_HOME'
        maven 'M2_HOME'
    }

    environment {
        IMAGE_NAME     = 'backend-app'
        IMAGE_TAG      = 'latest'
        REGISTRY       = 'localhost:5000'
        REGISTRY_IMAGE = "${REGISTRY}/${IMAGE_NAME}:${IMAGE_TAG}"
        DOCKER_NETWORK = 'devops-net'
        MYSQL_ROOT_PWD = 'root'
        MYSQL_DB       = 'test_db'
    }

    stages {
        stage('Checkout') {
            steps {
                git branch: 'main', url: 'https://github.com/med-salah03/gestion-projets-backend.git'
            }
        }

        stage('Build & Test Maven') {
            steps {
                sh 'mvn clean package'
            }
        }

        stage('Docker Build') {
            steps {
                sh 'docker build -t ${IMAGE_NAME}:${IMAGE_TAG} .'
            }
        }

        stage('Docker Push') {
            steps {
                withCredentials([usernamePassword(credentialsId: 'registry-creds',
                                                  usernameVariable: 'REG_USER',
                                                  passwordVariable: 'REG_PASS')]) {
                    sh '''
                        echo "$REG_PASS" | docker login ${REGISTRY} -u "$REG_USER" --password-stdin
                        docker tag ${IMAGE_NAME}:${IMAGE_TAG} ${REGISTRY_IMAGE}
                        docker push ${REGISTRY_IMAGE}
                    '''
                }
            }
        }

        stage('Deploiement MySQL') {
            steps {
                sh '''
                    docker network inspect ${DOCKER_NETWORK} >/dev/null 2>&1 || docker network create ${DOCKER_NETWORK}

                    if [ -z "$(docker ps -aq -f name=^mysql$)" ]; then
                        docker run -d --name mysql \
                            --network ${DOCKER_NETWORK} \
                            -e MYSQL_ROOT_PASSWORD=${MYSQL_ROOT_PWD} \
                            -e MYSQL_DATABASE=${MYSQL_DB} \
                            -p 3306:3306 \
                            -v mysql-data:/var/lib/mysql \
                            mysql:8.0
                    else
                        docker start mysql
                    fi

                    echo "Attente de MySQL..."
                    for i in $(seq 1 30); do
                        if docker exec mysql mysqladmin ping -h 127.0.0.1 -uroot -p${MYSQL_ROOT_PWD} --silent; then
                            echo "MySQL est pret"; exit 0
                        fi
                        sleep 3
                    done
                    echo "MySQL ne repond pas"; exit 1
                '''
            }
        }

        stage('Deploiement backend-app') {
            steps {
                withCredentials([usernamePassword(credentialsId: 'registry-creds',
                                                  usernameVariable: 'REG_USER',
                                                  passwordVariable: 'REG_PASS')]) {
                    sh '''
                        docker stop backend-app || true
                        docker rm backend-app || true

                        echo "$REG_PASS" | docker login ${REGISTRY} -u "$REG_USER" --password-stdin
                        docker pull ${REGISTRY_IMAGE}

                        docker run -d --name backend-app \
                            --network ${DOCKER_NETWORK} \
                            -p 8089:8080 \
                            -e SPRING_DATASOURCE_URL="jdbc:mysql://mysql:3306/${MYSQL_DB}?createDatabaseIfNotExist=true" \
                            -e SPRING_DATASOURCE_USERNAME=root \
                            -e SPRING_DATASOURCE_PASSWORD=${MYSQL_ROOT_PWD} \
                            ${REGISTRY_IMAGE}
                    '''
                }
            }
        }

        stage('Verification') {
            steps {
                sh '''
                    for i in $(seq 1 30); do
                        if docker logs backend-app 2>&1 | grep -q "Started BackendApplication"; then
                            break
                        fi
                        sleep 3
                    done

                    docker ps
                    docker logs backend-app

                    docker logs backend-app 2>&1 | grep -q "Started BackendApplication"
                '''
            }
        }
    }

    post {
        always {
            sh 'docker logout ${REGISTRY} || true'
        }
    }
}
