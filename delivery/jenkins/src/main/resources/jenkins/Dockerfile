FROM jenkins/jenkins:2.580.3-slim-jdk25

# The plugins that pipelines need. They are downloaded once, when this image is built.
RUN JAVA_OPTS=-Xmx420m jenkins-plugin-cli --plugins \
    workflow-job:1624.ve973eb_34e031 \
    workflow-basic-steps:1135.va_71e373564a_3 \
    workflow-durable-task-step:1479.v56e587f413a_7 \
    pipeline-model-definition:2.2296.vdf475b_647b_d8 \
    pipeline-input-step:569.v0f8e151653c2 \
    credentials-binding:728.v902a_273b_8947 \
    plain-credentials:199.v9f8e1f741799

COPY prepare.groovy /usr/share/jenkins/ref/init.groovy.d/prepare.groovy
