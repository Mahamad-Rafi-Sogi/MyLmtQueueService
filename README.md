
---
# LMT Queue System

A Spring Boot application for managing print job queues, provisioning, and printer gateway integration.

## Table of Contents

- [Overview](#overview)
- [Features](#features)
- [Tech Stack](#tech-stack)
- [Setup & Installation](#setup--installation)
- [Build & Run](#build--run)
- [Testing](#testing)
- [API Endpoints](#api-endpoints)
    - [PrinterService / PosQSystem](#printersystem--posqsystem)
    - [PrinterGateWaySystem](#printergatewaysystem)
    - [ProvisioningSystem](#provisioningsystem)
- [Postman Collection](#postman-collection)
- [License](#license)

---

## Overview

LMT Queue System is a RESTful service for managing print jobs, printer provisioning, and printer gateway state. It supports enqueueing/dequeueing jobs, updating printer states, and provisioning printer identifiers (lniata).

## Features

- Enqueue and dequeue print jobs
- Retrieve jobs by lniata
- Change printer state (e.g., STOPPED, HELD)
- Provision, update, and delete lniata
- API documented via Postman collection

## Tech Stack

- Java
- Spring Boot
- Spring Data JPA
- Maven
- SQL (database)
- Postman (API documentation/testing)

## Setup & Installation

1. **Clone the repository:**
   ```sh
   git clone <your-repo-url>
   cd <your-project-directory>
   ```

2. **Configure the database:**
    - Update `application.properties` with your DB credentials.

3. **Import Postman Collection:**
    - Use `LMT Queue System - Local.postman_collection.json` in Postman for API testing.

## Build & Run

**Build the project:**
```sh
mvn clean install
```

**Run the application:**
```sh
mvn spring-boot:run
```
or
```sh
java -jar target/<your-jar-file>.jar
```

The server will start at `http://localhost:8080`.

## Testing

**Run all tests:**
```sh
mvn test
```

## API Endpoints

### PrinterService / PosQSystem

#### Enqueue Print Job

- **POST** `/api/v1/enqueue`
- **Body:**
  ```json
  {
    "lniata": "ABC111",
    "data": "D3"
  }
  ```
- **Description:** Adds a print job to the queue for the specified lniata.

---

### PrinterGateWaySystem

#### Retrieve Job from Queue

- **GET** `/api/v1/retrieve/{lniata}`
- **Description:** Retrieves the next print job for the given lniata.

#### Status Change

- **POST** `/api/v1/state-change`
- **Body:**
  ```json
  {
    "lniata": "ABC111",
    "state": "STOPPED"
  }
  ```
- **Description:** Changes the state of the printer (e.g., STOPPED, HELD).

#### Dequeue a Job

- **POST** `/api/v1/dequeue/{lniata}`
- **Description:** Removes the next job from the queue for the given lniata.

---

### ProvisioningSystem

#### Create lniata

- **POST** `/api/v1/provision`
- **Body:**
  ```json
  {
    "lniata": "ABC111"
  }
  ```
- **Description:** Provisions a new lniata (printer identifier).

#### Update lniata

- **PUT** `/api/v1/provision/{lniata}`
- **Body:**
  ```json
  {
    "lniata": "ABC111"
  }
  ```
- **Description:** Updates an existing lniata.

#### Delete lniata

- **DELETE** `/api/v1/provision/{lniata}`
- **Description:** Deletes the specified lniata.

---
## H2 Database

The H2 database is an open-source, lightweight, in-memory (or file-based) relational database written in Java. It is commonly used for development, testing, and prototyping with Spring Boot applications due to its easy setup and zero external dependencies.

**Key points about H2:**
- Can run in-memory (data lost on restart) or persist data to disk.
- Supports standard SQL and JDBC.
- Integrates seamlessly with Spring Boot; auto-configures with minimal setup.
- Web console available at `/h2-console` (enable in `application.properties`).

**Example Spring Boot configuration in `application.properties`:**
```
spring.datasource.url=jdbc:h2:mem:testdb
spring.datasource.driver-class-name=org.h2.Driver
spring.datasource.username=sa
spring.datasource.password=
spring.h2.console.enabled=true
```

**Accessing the H2 Console:**
- Start your app and visit: [http://localhost:8080/h2-console](http://localhost:8080/h2-console)
- Use the JDBC URL from your config (e.g., `jdbc:h2:mem:testdb`).

**Use cases:**
- Fast prototyping
- Unit/integration testing
- Demo environments

For production, use a more robust database (e.g., PostgreSQL, MySQL).

---

## API Documentation (Swagger UI)

- Swagger UI is available for interactive API exploration and documentation.
- After starting the application, open your browser and navigate to:

    - [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)
    - or [http://localhost:8080/swagger-ui/](http://localhost:8080/swagger-ui/)

- The OpenAPI specification (JSON) is available at:
    - [http://localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs)

> **Note:** If Swagger UI is not enabled, add the following dependency to your `pom.xml`:
> ```xml
> <dependency>
>   <groupId>org.springdoc</groupId>
>   <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
>   <version>2.5.0</version>
> </dependency>

---

## Postman Collection

- The Postman collection file `LMT Queue System - Local.postman_collection.json` is included in the repository.
- Import it into Postman to test all endpoints with sample requests.

## License

This project is licensed under your chosen license.

---

**Note:** Update `<your-repo-url>`, `<your-project-directory>`, and `<your-jar-file>.jar` as appropriate. Add more details as needed for your specific implementation.