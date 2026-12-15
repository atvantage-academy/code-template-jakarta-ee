# The ticket app as a container image - with Open Liberty
# (target liberty, the default) or WildFly (target wildfly).
# Maven builds inside the image: the host needs no JDK.
#
#   docker build -t ticket-app .
#   docker build --target wildfly -t ticket-app .

# --- Build with Open Liberty: only the WAR and the driver ---
FROM maven:3.9-eclipse-temurin-21 AS build-liberty
WORKDIR /build
COPY pom.xml .
COPY src src
# Without the liberty profile: no server, no runnable JAR -
# the image brings the server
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
# The database lives in /data - a volume in compose.yaml
USER root
RUN mkdir /data && chown 1001:0 /data
USER 1001
COPY --chown=1001:0 src/main/config/liberty/server.xml /config/
# Installs the features that server.xml names
RUN features.sh
COPY --chown=1001:0 --from=build-liberty /build/target/jdbc/ /config/jdbc/
COPY --chown=1001:0 --from=build-liberty /build/target/ticket-app.war /config/apps/
RUN configure.sh
# Messages of the application on the console as well,
# not only in messages.log - docker compose logs shows them
ENV WLP_LOGGING_CONSOLE_LOGLEVEL=INFO
# Liberty takes the variable db.url from the environment
ENV DB_URL="jdbc:h2:file:/data/ticketdb;AUTO_SERVER=TRUE"
EXPOSE 9080

# --- Run with WildFly ---
FROM eclipse-temurin:21-jre AS wildfly
RUN useradd --uid 1001 --gid 0 --no-create-home wildfly \
    && mkdir /data && chown 1001:0 /data
COPY --chown=1001:0 --from=build-wildfly /build/target/server /opt/server
USER 1001
EXPOSE 9080
# -b 0.0.0.0: reachable from outside the container
CMD ["/opt/server/bin/standalone.sh", "-b", "0.0.0.0", \
     "-Djboss.http.port=9080", \
     "-Ddb.url=jdbc:h2:file:/data/ticketdb;AUTO_SERVER=TRUE"]
