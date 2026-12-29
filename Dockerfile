FROM maven:3-eclipse-temurin-27 AS build
WORKDIR /project
COPY . .
RUN --mount=type=cache,target=/root/.m2 mvn -q package dependency:copy-dependencies -Dmaven.test.skip=true -DincludeScope=runtime

FROM eclipse-temurin:27-jre
ARG SERVICE
COPY --from=build /project/${SERVICE}/target/*.jar /project/${SERVICE}/target/dependency/ /app/
ENTRYPOINT ["java", "-cp", "/app/*"]
