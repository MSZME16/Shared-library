def call(String dockerHubCredentialsID, String imageName) {
    withCredentials([usernamePassword(
        credentialsId: dockerHubCredentialsID,
        usernameVariable: 'DOCKERHUB_USERNAME',
        passwordVariable: 'DOCKERHUB_PASSWORD'
    )]) {
        sh '''
            set +x
            printf '%s\\n' "$DOCKERHUB_PASSWORD" | docker login --username "$DOCKERHUB_USERNAME" --password-stdin
        '''
    }

    echo 'Building and pushing Docker image...'
    withEnv(["JENKINS_DOCKER_IMAGE=${imageName}:${env.BUILD_NUMBER}"]) {
        sh 'docker build -t "$JENKINS_DOCKER_IMAGE" .'
        sh 'docker push "$JENKINS_DOCKER_IMAGE"'
    }
}
