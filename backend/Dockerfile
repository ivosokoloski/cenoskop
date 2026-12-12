# Backend image (docs/plan.md, step 9). Two stages: a big one that builds, a small one that runs.

# 1) Build. $BUILDPLATFORM = the machine doing the build: the jar is the same for every CPU,
#    so there is no need to run Maven under slow ARM emulation.
FROM --platform=$BUILDPLATFORM eclipse-temurin:25-jdk AS build
WORKDIR /workspace

# Dependencies first: this layer is reused while pom.xml does not change.
COPY .mvn .mvn
COPY mvnw pom.xml ./
RUN sh ./mvnw -B -q dependency:go-offline

# Then the code. Tests are skipped here because CI runs them (they need Docker).
COPY src src
RUN sh ./mvnw -B -q package -DskipTests

# Split the jar into layers: libraries change rarely, our code changes often.
RUN java -Djarmode=tools -jar target/*.jar extract --layers --application-filename app.jar --destination extracted

# 2) Run. Only a Java runtime, no compiler, no Maven, no source code.
FROM eclipse-temurin:25-jre
WORKDIR /app

# Do not run as root: if the app is broken into, the attacker gets few rights.
RUN useradd --system --no-create-home app
USER app

COPY --from=build /workspace/extracted/dependencies/ ./
COPY --from=build /workspace/extracted/spring-boot-loader/ ./
COPY --from=build /workspace/extracted/snapshot-dependencies/ ./
COPY --from=build /workspace/extracted/application/ ./

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]

