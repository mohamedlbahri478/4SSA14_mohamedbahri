# Jenkins LTS (JDK 17) + client Docker + plugin docker compose + plugins du pipeline
FROM jenkins/jenkins:lts-jdk17
USER root
# Client Docker officiel (binaire statique) + plugin "docker compose"
RUN curl -fsSL https://download.docker.com/linux/static/stable/x86_64/docker-27.3.1.tgz \
      | tar -xz --strip-components=1 -C /usr/local/bin docker/docker \
    && mkdir -p /usr/libexec/docker/cli-plugins \
    && curl -fsSL https://github.com/docker/compose/releases/download/v2.29.7/docker-compose-linux-x86_64 \
         -o /usr/libexec/docker/cli-plugins/docker-compose \
    && chmod +x /usr/libexec/docker/cli-plugins/docker-compose \
    && docker --version && docker compose version
USER jenkins
RUN jenkins-plugin-cli --plugins git workflow-aggregator pipeline-stage-view sonar \
    docker-workflow credentials-binding junit email-ext
# root pour pouvoir utiliser /var/run/docker.sock monte depuis l'hote
USER root
