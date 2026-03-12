FROM maven:3.9.8-eclipse-temurin-17 AS build
WORKDIR /workspace

COPY pom.xml .
COPY src ./src
RUN mvn -q -DskipTests package

FROM eclipse-temurin:17-jre-jammy
WORKDIR /app

RUN apt-get update \
    && apt-get install -y --no-install-recommends \
        iputils-ping \
        traceroute \
        dnsutils \
        telnet \
        netcat-openbsd \
    && rm -rf /var/lib/apt/lists/*

COPY --from=build /workspace/target/network-tools-web-0.0.1-SNAPSHOT.jar /app/app.jar

RUN chgrp -R 0 /app && chmod -R g=u /app
USER 1001

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
