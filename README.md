# Jenkins Pipeline Shared Library

> This document provides an overview of the Jenkins pipeline Share library for building and deploying Dockerized applications to Kubernetes cluster.


## Pipeline shared library Overview

In vars folder there are two function which are follow these stages to build, push, and deploy Docker images to dockerhub and a Kubernetes cluster:

1. **buildandPushDockerImage.groovy:** Build and push image to DockerHub.

2. **deployOnKubernetes.groovy:** Update kubernetes deployment with the new image versions and deploy it to kubernetes cluster.

## Pipeline shared library functions

### buildandPushDockerImage.groovy:

```groovy
@Library('shared_library') _

node {
    checkout scm
    buildandPushDockerImage('DockerHub', 'your-dockerhub-user/your-image')
}
```

Configure this repository as `shared_library` under Jenkins Pipeline Libraries.
Run the step on an agent with a Docker CLI, access to the Docker daemon, and a
`Dockerfile` in the checked-out workspace. Set up a Jenkins Username with password
credential with the ID `DockerHub` and store a Docker Hub token with write access
to the image repository as the password. The step tags the image with the Jenkins
build number and sends the token to `docker login` through standard input.

### deployOnKubernetes.groovy:

```
#!/usr/bin/env groovy

// KubernetesCredentialsID 'KubeConfig file'
def call(String k8sCredentialsID, String imageName) {
    
    // Update deployment.yaml with new Docker Hub image
    sh "sed -i 's|image:.*|image: ${imageName}:${BUILD_NUMBER}|g' myapp-deployment.yml"

    // login to k8s Cluster via KubeConfig file
    withCredentials([file(credentialsId: "${k8sCredentialsID}", variable: 'KUBECONFIG_FILE')]) {
        sh "export KUBECONFIG=${KUBECONFIG_FILE} && kubectl apply -f myapp-deployment.yml"
    }
}
```
