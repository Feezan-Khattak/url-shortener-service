# URL Shortener Service

A distributed, high-performance URL shortener built with **Spring Boot**, **H2 database**, and a **Snowflake-based unique ID generator**.

This project uses **Base62 encoding** to generate short codes for URLs and can be extended to multi-instance setups with Redis for worker ID coordination.

---

## Features

- Generate unique short URLs using Snowflake IDs
- Base62 encoding for short codes
- In-memory H2 database for development
- Optional Redis coordination for multi-instance deployments
- REST API endpoints for shortening and redirecting URLs

---

## Technologies Used

- Java 21
- Spring Boot
- Spring Data JPA
- H2 Database (In-Memory)
- Lombok
- Maven
- Redis (optional for distributed worker ID coordination)

---

## Getting Started

### Prerequisites

- Java 21+
- Maven 3.8+
- (Optional) Redis server for distributed worker IDs

---

### H2 Database Configuration

```yaml
spring:
  datasource:
    url: jdbc:h2:mem:url-shortener-db
    driver-class-name: org.h2.Driver
    username: sa
    password: 
  jpa:
    hibernate:
      ddl-auto: update
    show-sql: true
  h2:
    console:
      enabled: true
      path: /h2-console
```

- Access H2 console: http://localhost:8080/h2-console
- JDBC URL: jdbc:h2:mem:url-shortener-db, Username: sa, Password: blank

## Build & Run
``` bash
    mvn clean install
    mvn spring-boot:run
```

## API Endpoints

1. Shorten URL

### Request:
```bash
    curl -X POST http://localhost:8080/api/url/shorten -H "Content-Type: application/json" -d '{
  "longUrl": "https://www.google.com"
}'
```
### Response:
``` json
{
"shortUrl": "http://localhost:8080/n4iVxWhsGI"
}
```

2. Redirect Short URL
```json
   curl -v http://localhost:8080/api/n4iVxWhsGI
```

- Returns HTTP 302 FOUND
- Redirects to original URL

## Snowflake ID Generator
- Uses the id-generator-lib
- Generates time-ordered, distributed, unique IDs
- Base62-encoded for short URLs

## Bean Configuration (Spring Boot)
```java
   @Bean
   public SnowflakeIdGenerator idGenerator() {
      WorkerIdProvider workerIdProvider = new InMemoryWorkerIdProvider(1);
      return new SnowflakeIdGenerator(1, workerIdProvider, 1700000000000L);
   }
```
- For production, use RedisWorkerIdProvider to avoid worker ID collisions in multiple instances.

## Project Structure

```text
url-shortner/
├── id-generator-lib/          # Snowflake ID generator library
├── url-shortener-service/     # Spring Boot service
│   ├── src/main/java/
│   │   ├── controller/
│   │   ├── entities/
│   │   ├── repository/
│   │   └── service/
│   └── src/main/resources/
│       └── application.yml
└── pom.xml                    # Parent POM
```

## Notes
- H2 database is in-memory: data will be lost on app restart. For persistence, switch to file-based H2 or PostgreSQL.
- Redis coordination is optional, recommended for multi-instance deployments.
- Lombok is used for boilerplate reduction (`@Data` annotations). Ensure annotation processing is enabled in your IDE.
