FROM maven:3.9.9-eclipse-temurin-21 AS build
ARG MODULO
WORKDIR /src
COPY . .
RUN --mount=type=cache,target=/root/.m2,sharing=locked \
    mvn -B -q -pl ${MODULO} -am package \
      -DskipTests -Dcheckstyle.skip -Dspotbugs.skip -Djacoco.skip \
 && cp ${MODULO}/target/${MODULO}-*-SNAPSHOT.jar /app.jar

FROM eclipse-temurin:21-jre
RUN useradd --system --create-home donatrack
WORKDIR /app
COPY --from=build /app.jar app.jar
USER donatrack
ENV TZ=America/Argentina/Buenos_Aires \
    JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=70 -Duser.timezone=America/Argentina/Buenos_Aires -Dfile.encoding=UTF-8"
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
