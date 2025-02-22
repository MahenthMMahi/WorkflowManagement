# Use an official OpenJDK image as a base
FROM openjdk:17-jdk-slim

# Use an official Maven image to build the JAR
FROM maven:latest AS builder

# Set the working directory in the container
WORKDIR /app

# Copy the pom.xml and the source code into the container
COPY pom.xml ./
COPY src ./src

# Build the JAR file using Maven
RUN mvn clean package -DskipTests

# Use an official OpenJDK image to run the JAR
FROM openjdk:17-jdk-slim

# Set the working directory in the container
WORKDIR /app

# Copy the JAR file from the builder image
COPY --from=builder /app/target/tm-0.0.1-SNAPSHOT.jar app.jar

# Expose the application port
EXPOSE 8080

# Define the default command to run the application
ENTRYPOINT ["java", "-jar", "app.jar"]
