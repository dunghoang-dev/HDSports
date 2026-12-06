
# =====================================================
# HDSPORTS - DOCKER BUILD FOR RENDER
# Java 21 + Maven + Tomcat 10.1
# =====================================================

# STAGE 1 - BUILD WAR
FROM maven:3.9-eclipse-temurin-21 AS build

WORKDIR /work

# Copy Maven configuration
COPY pom.xml ./

# Download dependencies
RUN mvn -B -q dependency:go-offline

# Copy Java source and web resources
COPY src ./src
COPY web ./web

# Build WAR
RUN mvn -B -q -DskipTests package


# STAGE 2 - TOMCAT RUNTIME
FROM tomcat:10.1-jdk21-temurin

# Configure Tomcat port and environment variables
RUN sed -i 's/port="8080" protocol="HTTP\/1.1"/port="10000" protocol="HTTP\/1.1"/' \
       /usr/local/tomcat/conf/server.xml \
    && sed -i 's/<Server port="8005"/<Server port="-1"/' \
       /usr/local/tomcat/conf/server.xml \
    && mkdir -p /usr/local/tomcat/conf/Catalina/localhost \
    && printf '\norg.apache.tomcat.util.digester.PROPERTY_SOURCE=org.apache.tomcat.util.digester.EnvironmentPropertySource\n' \
       >> /usr/local/tomcat/conf/catalina.properties


# Install JDBC driver in Tomcat
COPY --from=build \
    /root/.m2/repository/com/mysql/mysql-connector-j/8.4.0/mysql-connector-j-8.4.0.jar \
    /usr/local/tomcat/lib/

# JNDI configuration without hardcoded credentials
COPY cloud/HDSports.xml \
    /usr/local/tomcat/conf/Catalina/localhost/HDSports.xml

# Deploy application
COPY --from=build \
    /work/target/HDSports.war \
    /usr/local/tomcat/webapps/HDSports.war

# Include demo product images for Render
COPY cloud/demo-products/ /usr/local/tomcat/uploads/products/

# Default settings
ENV HD_CHAT_OLLAMA_ENABLED=false
ENV PORT=10000
ENV HDSPORTS_PROJECT_DIR=/usr/local/tomcat
ENV JAVA_OPTS="-Dorg.apache.tomcat.util.digester.PROPERTY_SOURCE=org.apache.tomcat.util.digester.EnvironmentPropertySource"

EXPOSE 10000

# Start Tomcat
CMD ["catalina.sh", "run"]
