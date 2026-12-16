# Jenkins LTS (JDK 17) + client Docker + plugin docker compose + plugins du pipeline
FROM jenkins/jenkins:lts-jdk17
USER root
RUN apt-get update \
    && apt-get install -y --no-install-recommends docker.io curl \
    && mkdir -p /usr/libexec/docker/cli-plugins \
    && curl -fsSL https://github.com/docker/compose/releases/download/v2.29.7/docker-compose-linux-x86_64 \
         -o /usr/libexec/docker/cli-plugins/docker-compose \
    && chmod +x /usr/libexec/docker/cli-plugins/docker-compose \
    && rm -rf /var/lib/apt/lists/*
USER jenkins
RUN jenkins-plugin-cli --plugins git workflow-aggregator pipeline-stage-view sonar \
    docker-workflow credentials-binding junit email-ext
# root pour pouvoir utiliser /var/run/docker.sock monte depuis l'hote
USER root
