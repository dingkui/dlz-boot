# syntax=docker/dockerfile:1
ARG BOOT_MAJOR=3

FROM eclipse-temurin:17-jre-jammy AS runtime
WORKDIR /app
ENV SPRING_PROFILES_ACTIVE=docker
EXPOSE 8080
USER 10001:10001
ENTRYPOINT ["java", "-Dfile.encoding=UTF-8", "-Duser.home=/tmp", "-jar", "/app/demo.jar"]

# Only the selected local executable is copied into the runtime image.
FROM scratch AS jar-2
COPY test/boot2/target/dlz-boot2-demo-admin-*.jar /demo.jar
FROM scratch AS jar-3
COPY demo/admin/target/dlz-boot-demo-admin-*.jar /demo.jar
FROM scratch AS jar-4
COPY test/boot4/target/dlz-boot4-demo-admin-*.jar /demo.jar
FROM jar-${BOOT_MAJOR} AS local-jar

FROM runtime AS local
COPY --from=local-jar /demo.jar /app/demo.jar

FROM maven:3.9-eclipse-temurin-17 AS build
ARG BOOT_MAJOR
WORKDIR /src
COPY pom.xml ./
COPY core/ core/
COPY app/ app/
COPY addon/ addon/
COPY starters/ starters/
COPY demo/ demo/
COPY test/ test/
RUN --mount=type=cache,target=/root/.m2/repository \
    --mount=type=secret,id=maven_settings,target=/root/.m2/settings.xml \
    case "${BOOT_MAJOR}" in \
      2) profiles=boot2,test; module=test/boot2 ;; \
      3) profiles=demo;       module=demo/admin ;; \
      4) profiles=test;       module=test/boot4 ;; \
      *) exit 1 ;; \
    esac && \
    mvn -B -ntp -P"${profiles}" -pl "${module}" -am -Dmaven.test.skip=true package && \
    cp "${module}/target/"dlz-boot*-demo-admin-*.jar /tmp/demo.jar

FROM runtime AS demo
COPY --from=build /tmp/demo.jar /app/demo.jar
