# The ticket import as a container image - with Open Liberty
# (target liberty, the default) or WildFly (target wildfly).
# Maven builds inside the image: the host needs no JDK.
#
#   docker build -t ticket-import .
#   docker build --target wildfly -t ticket-import .

# --- Test data: 1000 tickets in /imports ---
FROM eclipse-temurin:21-jdk AS testdata
WORKDIR /build
COPY tools tools
RUN java tools/LegacyCsvGenerator.java \
    --out /imports/legacy-tickets.csv

# --- Build with Open Liberty: only the WAR and the driver ---
FROM maven:3.9-eclipse-temurin-21 AS build-liberty
WORKDIR /build
COPY pom.xml .
COPY src src
RUN --mount=type=cache,target=/root/.m2 \
    mvn -B -P '!liberty' package -DskipTests \
    && mvn -B dependency:copy-dependencies \
       -DincludeArtifactIds=h2 -DoutputDirectory=target/jdbc

# --- Build with WildFly: Galleon provisions the server ---
FROM maven:3.9-eclipse-temurin-21 AS build-wildfly
WORKDIR /build
COPY pom.xml .
COPY src src
RUN --mount=type=cache,target=/root/.m2 \
    mvn -B -Pwildfly package -DskipTests

# --- Run with Open Liberty ---
FROM icr.io/appcafe/open-liberty:26.0.0.11-kernel-slim-java21-openj9-ubi-minimal AS liberty
# The job repository lives in /data - a volume in compose.yaml
USER root
RUN mkdir /data && chown 1001:0 /data
USER 1001
COPY --chown=1001:0 --from=testdata /imports /imports
COPY --chown=1001:0 src/main/config/liberty/server.xml /config/
# Installs the features that server.xml names
RUN features.sh
COPY --chown=1001:0 --from=build-liberty /build/target/jdbc/ /config/jdbc/
COPY --chown=1001:0 --from=build-liberty /build/target/ticket-import.war /config/apps/
RUN configure.sh
# Messages of the application on the console as well,
# not only in messages.log - docker compose logs shows them
ENV WLP_LOGGING_CONSOLE_LOGLEVEL=INFO
# Liberty takes the variable db.url from the environment
ENV DB_URL="jdbc:h2:file:/data/importdb;NON_KEYWORDS=VALUE"
EXPOSE 9082

# --- Run with WildFly ---
FROM eclipse-temurin:21-jre AS wildfly
RUN useradd --uid 1001 --gid 0 --no-create-home wildfly \
    && mkdir /data && chown 1001:0 /data
COPY --chown=1001:0 --from=testdata /imports /imports
COPY --chown=1001:0 --from=build-wildfly /build/target/server /opt/server
USER 1001
EXPOSE 9082
# -b 0.0.0.0: reachable from outside the container
CMD ["/opt/server/bin/standalone.sh", "-b", "0.0.0.0", \
     "-Djboss.http.port=9082", \
     "-Dbatch.db.url=jdbc:h2:file:/data/importdb;NON_KEYWORDS=VALUE"]
