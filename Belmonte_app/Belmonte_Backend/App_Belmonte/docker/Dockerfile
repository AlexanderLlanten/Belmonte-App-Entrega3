FROM maven:3.9.11-eclipse-temurin-21 AS build
ARG MODULO
WORKDIR /workspace
COPY pom.xml ./
COPY ms-usuarios/pom.xml ms-usuarios/pom.xml
COPY ms-traslados/pom.xml ms-traslados/pom.xml
COPY ms-qr/pom.xml ms-qr/pom.xml
COPY api-gateway/pom.xml api-gateway/pom.xml
COPY ${MODULO}/src ${MODULO}/src
RUN mvn -B -pl ${MODULO} -am -DskipTests package

FROM eclipse-temurin:21-jre
ARG MODULO
WORKDIR /app
RUN groupadd -r belmonte && useradd --no-log-init -r -g belmonte belmonte
COPY --from=build /workspace/${MODULO}/target/${MODULO}-1.0.0.jar /app/app.jar
USER belmonte
ENTRYPOINT ["java","-jar","/app/app.jar"]
