# Use a base image with Java and Maven
FROM maven:3.8.6-openjdk-11-slim AS build

# Set working directory
WORKDIR /app

# Copy the project files
COPY pom.xml .
COPY src/ ./src/

# Download dependencies and build the project
RUN mvn clean install -DskipTests

# Run the tests
CMD ["mvn", "test"]
