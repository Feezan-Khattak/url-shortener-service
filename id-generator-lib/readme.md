# id-generator-core

A **high-performance distributed unique ID generator** based on **Twitter Snowflake** algorithm.  
Designed for **microservices architectures**, this library can generate millions of unique IDs per second without collisions.

---

## Features

- **Distributed & scalable** — multiple instances across services can generate unique IDs simultaneously.
- **Time-ordered IDs** — IDs increase with time, making sorting easy.
- **Configurable datacenter & worker IDs** — supports multiple regions or clusters.
- **Optional Redis coordination** — prevents worker ID collisions in a multi-instance setup.
- **Framework-agnostic core** — works in plain Java or Spring Boot applications.

---

## How it works (Twitter Snowflake Overview)

A generated ID is a **64-bit long** divided as follows:

| Bits | Purpose |
|------|---------|
| 41   | Timestamp in milliseconds (custom epoch) |
| 5    | Datacenter ID |
| 5    | Worker/Machine ID |
| 12   | Sequence number within the same millisecond |

**Key properties:**

- IDs are **unique across all machines and datacenters**.
- **Sequence resets every millisecond**, allowing up to 4096 IDs/ms per instance.
- Total timestamp range supports ~69 years with a custom epoch.

**Workflow:**

1. Worker ID is assigned per instance (via Redis or manually for local/dev).
2. Each instance generates IDs **locally**.
3. If multiple IDs are generated in the same millisecond, a sequence counter ensures uniqueness.
4. Clock rollback detection ensures safety against time drift.

---

## Getting Started (Spring Boot)

### 1. Add dependency (Maven)

```xml
<dependency>
    <groupId>lib.idgen</groupId>
    <artifactId>id-generator-lib</artifactId>
    <version>1.0.0</version>
</dependency>

<!-- Spring Data Redis for Worker ID coordination -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-redis</artifactId>
    <version>4.0.4</version>
</dependency>
```
## 2. Configure Redis

Add connection details in your `application.yml`:

```yaml
spring:
  redis:
    host: localhost
    port: 6379
    password: 
```

Create a `StringRedisTemplate` bean manually:

```java
@Configuration
public class RedisConfig {

    @Bean
    public StringRedisTemplate stringRedisTemplate(RedisConnectionFactory factory) {
        return new StringRedisTemplate(factory);
    }
}
```

Create a `StringRedisTemplate` bean manually:

```java
@Configuration
public class RedisConfig {

    @Bean
    public StringRedisTemplate stringRedisTemplate(RedisConnectionFactory factory) {
        return new StringRedisTemplate(factory);
    }
}
```
This allows the library to safely acquire a unique worker ID across multiple instances.

## 3. Initialize Snowflake Generator

```java
@Configuration
public class IdGeneratorSetup {

    @Bean
    public SnowflakeIdGenerator idGenerator(StringRedisTemplate redisTemplate) {
        WorkerIdProvider workerIdProvider = new RedisWorkerIdProvider(redisTemplate);

        long datacenterId = 1;
        long customEpoch = 1700000000000L; // adjust as needed

        return new SnowflakeIdGenerator(datacenterId, workerIdProvider, customEpoch);
    }
}
```
## 4. Usage in Services

```java
@Service
public class UserService {

    private final SnowflakeIdGenerator idGenerator;

    public UserService(SnowflakeIdGenerator idGenerator) {
        this.idGenerator = idGenerator;
    }

    public long createUserId() {
        return idGenerator.nextId();
    }
}
```

- Simply call `nextId()` wherever you need a unique ID.
- Can be reused for user IDs, order IDs, payment IDs, etc.

## Notes

- **No central API calls** — IDs are generated locally for performance.
- **Redis is only used for worker ID coordination** in multi-instance setups.
- **Clock synchronization is important** — use NTP or cloud time sync to avoid duplicate IDs.
- Can scale to **millions of IDs per second** across your services.

## Optional: Using InMemoryWorkerIdProvider (Local / Dev)

The library also provides an **`InMemoryWorkerIdProvider`** implementation of `WorkerIdProvider`.  
This is useful for:

- **Local development** or single-instance applications
- **Unit testing** without needing Redis
- Quick demos or experiments

It allows you to generate unique IDs **without any external coordination**.

---

### Example Setup

```java
public class Main {
    public static void main(String[] args) {
        // 1. Use a fixed worker ID (e.g., 1)
        WorkerIdProvider workerIdProvider = new InMemoryWorkerIdProvider(1);

        // 2. Create Snowflake ID generator
        long datacenterId = 1;
        long customEpoch = 1700000000000L;
        SnowflakeIdGenerator generator = new SnowflakeIdGenerator(datacenterId, workerIdProvider, customEpoch);

        // 3. Generate IDs
        long id = generator.nextId();
        System.out.println("Generated ID: " + id);
    }
}
```
## Notes

- Use this only for **single-instance setups**.
- For multi-instance production apps, use `RedisWorkerIdProvider` to avoid worker ID collisions.
- Still fully compatible with the same `SnowflakeIdGenerator` logic.