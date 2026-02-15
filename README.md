# Routing Service

## Description

Spring Boot 4 / WebFlux application to calculate the **land route** between two countries by using their `cca3` codes. Data is fetched from: [countries.json](https://raw.githubusercontent.com/mledoze/countries/master/countries.json)

## Build & Run Instructions

### Prerequisites
- Java 21 or higher installed
- Maven Wrapper (bundled with the project)
- Internet connection to fetch countries data
- Execute all commands from the root directory of the project

### Run the Application using Maven wrapper
```bash
./mvnw spring-boot:run
```

### Build the Application
Use the Maven Wrapper to build the project:
```bash
./mvnw clean package
```

### Run the packaged JAR directly
After building, run the application using:
```bash
java -jar target/routing-service-0.0.1-SNAPSHOT.jar
```

### Notes
The service only calculates land routes; islands or countries without land borders will not produce a route