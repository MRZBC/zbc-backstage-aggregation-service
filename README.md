# ZBC Backstage Aggregation Service

[![Java](https://img.shields.io/badge/Java-17-blue.svg)](https://adoptium.net/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5.15-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Apache Dubbo](https://img.shields.io/badge/Apache%20Dubbo-3.2.15-red.svg)](https://dubbo.apache.org/)
[![Sa-Token](https://img.shields.io/badge/Sa--Token-1.44.0-orange.svg)](https://sa-token.cc/)
[![MyBatis](https://img.shields.io/badge/MyBatis-3.0.5-purple.svg)](https://mybatis.org/)
[![License](https://img.shields.io/badge/License-Apache%202.0-blue.svg)](LICENSE)

A **Backend-For-Frontend (BFF)** aggregation service for an admin console. Built with **Spring Boot 3 + Apache Dubbo**,
it acts as a lightweight orchestration layer — no database of its own — composing responses from ~15+ downstream
microservices via Dubbo RPC and exposing unified REST APIs to the frontend.

> **Note**: This is an open-source version of a production admin-console aggregation layer. Credentials, internal Maven
> repo URLs, and environment-specific configurations have been sanitized from the repository.

---

## 🏗️ System Architecture

```
┌────────────────────────────────────────────────────────────────────┐
│                       Admin Console Frontend                       │
│           (Vue / React / Any SPA — consumes REST APIs)             │
└────────────────────────────────┬───────────────────────────────────┘
                                 │ HTTP / JSON
                                 ▼
┌────────────────────────────────────────────────────────────────────┐
│               backstage-aggregation-service (BFF Layer)            │
│                                                                    │
│   ┌──────────────┐  ┌────────────────┐  ┌──────────────────────┐   │
│   │  Controllers │──▶  Service Impl  │──▶  @DubboReference     │   │
│   │  (REST API)  │  │  (Orchestrator)│  │  (RPC Calls)         │   │
│   └──────────────┘  └────────────────┘  └───────┬──────────────┘   │
│                                                  │                 │
│   ┌──────────────────────────────────────────────┴──────────────┐  │
│   │  Cross-Cutting: Sa-Token Auth │ Caffeine Cache │ Async      │  │
│   └─────────────────────────────────────────────────────────────┘  │
└────────────────────────────────┬───────────────────────────────────┘
                                 │ Dubbo RPC (ZooKeeper Registry)
                                 ▼
┌────────────────────────────────────────────────────────────────────┐
│                    zbc-user-service (User Center)                  │
│                                                                    │
│   ┌──────────────┐  ┌────────────────┐  ┌──────────────────────┐   │
│   │  Dubbo       │  │  Service Impl  │  │  MySQL + Redis       │   │
│   │  Interfaces  │──▶  + AOP Aspect  │──▶  (Persistence)       │   │
│   └──────────────┘  └────────────────┘  └──────────────────────┘   │
└────────────────────────────────────────────────────────────────────┘
```

### Layer Map

| Layer                 | Package                              | Role                                                                     |
|-----------------------|--------------------------------------|--------------------------------------------------------------------------|
| **Controller**        | `controller/`                        | Request mapping, parameter validation, thin delegation                   |
| **Service Interface** | `service/`                           | Business logic contracts                                                 |
| **Service Impl**      | `service/impl/`                      | Dubbo RPC orchestration, data transformation, business validation        |
| **Domain Models**     | `domain/model/`                      | Internal domain objects                                                  |
| **Request DTOs**      | `domain/request/`                    | Inbound JSON payloads                                                    |
| **View Objects**      | `domain/vo/`                         | Outbound JSON DTOs                                                       |
| **Auth**              | `satoken/`                           | Sa-Token JWT interceptors, filters, auth listener                        |
| **Config**            | `configurer/`                        | Spring beans, async executor, Caffeine cache, Sa-Token, Aliyun clients   |
| **Exception**         | `exception/`                         | `BlException` (business), `GlobalExceptionHandler` (`@ControllerAdvice`) |
| **Common**            | `common/enums/`, `common/constants/` | Error codes, file types, shared constants                                |
| **Filter**            | `filter/`                            | `RequestLogFilter` — request logging at highest precedence               |

---

## ✨ Features

- **Unified REST Gateway** — Single entry point for the admin console frontend
- **BFF Orchestration** — Aggregates, transforms, and routes data from multiple downstream services
- **Manager / Admin User Management** — Login (with slider CAPTCHA), CRUD, enable/disable, pagination
- **RBAC (Roles & Permissions)** — Role-based menu tree, button-level permissions, role CRUD
- **Department Management** — Hierarchical department tree with CRUD operations
- **Channel User Management** — Distribution channel user management with data statistics
- **JWT Authentication** — Sa-Token based token validation with Redis-backed sessions
- **Caffeine Local Cache** — Cached menu/permission data for fast access
- **Async Processing** — Configurable async thread pool for background tasks
- **Unified Response Envelope** — Every endpoint returns `ResponseEntity<APIResponse<T>>`
- **Global Exception Handling** — `@ControllerAdvice` catches all exceptions with structured error responses

---

## 🛠 Tech Stack

| Category                | Technology                     | Version                    |
|-------------------------|--------------------------------|----------------------------|
| **Framework**           | Spring Boot                    | 3.5.15                     |
| **Language**            | Java                           | 17 (Temurin/Corretto)      |
| **RPC**                 | Apache Dubbo                   | 3.2.15                     |
| **Service Discovery**   | ZooKeeper (Curator 5)          | managed by Dubbo BOM       |
| **Auth**                | Sa-Token (JWT + Redis)         | 1.44.0                     |
| **ORM**                 | MyBatis Spring Boot Starter    | 3.0.5                      |
| **Database**            | MySQL + HikariCP               | 8.0.33                     |
| **Cache (Local)**       | Caffeine                       | 3.2.4                      |
| **Cache (Distributed)** | Redis (Lettuce)                | managed by Spring Boot BOM |
| **JSON**                | Fastjson2                      | 2.0.56                     |
| **Excel**               | EasyExcel                      | 4.0.3                      |
| **Validation**          | Jakarta Validation             | managed by Spring Boot BOM |
| **Code Gen**            | Lombok                         | 1.18.40                    |
| **Build**               | Gradle                         | 8.13                       |
| **Cloud SDK**           | Aliyun SDK (OSS + AFS CAPTCHA) | 4.5.13                     |

---

## 📁 Project Structure

```
zbc-backstage-aggregation-service/
├── build.gradle                              # Root build: Java 17, Maven publish, sources/javadoc JARs
├── settings.gradle                           # Multi-module: includes core subproject
├── gradle.properties.template                # Template for credentials (gitignored)
├── CLAUDE.md                                 # Claude Code project instructions
├── gradlew / gradlew.bat                     # Gradle wrapper (8.13)
├── gradle/wrapper/                           # Wrapper JAR + properties
└── zbc-backstage-aggregation-service-core/   # ★ Main application module
    ├── build.gradle                          # Spring Boot 3.5 + Dubbo + all dependencies
    └── src/main/java/com/zbc/service/backstage/aggregation/
        ├── Main.java                         # @SpringBootApplication entry point
        ├── controller/
        │   ├── ManagerController.java        # Manager user APIs (/back-api/v1/manager/*)
        │   ├── SystemController.java         # System/org/role APIs (/back-api/v1/system/*)
        │   ├── ChannelUserController.java    # Channel user APIs (/back-api/v1/channel-user/*)
        │   └── CacheController.java          # Cache refresh (/back-api/v1/cache/*)
        ├── service/
        │   ├── ManagerService.java           # Manager business interface
        │   ├── SystemService.java            # System/org business interface
        │   ├── ChannelUserService.java       # Channel user business interface
        │   └── impl/
        │       ├── ManagerServiceImpl.java   # Manager + menu/button orchestration
        │       ├── SystemServiceImpl.java    # Department + role orchestration
        │       ├── ChannelUserServiceImpl.java # Channel user orchestration
        │       ├── MenuConfigServiceImpl.java  # Menu cache initialization
        │       └── InternalService.java      # Internal helper (non-RPC)
        ├── domain/
        │   ├── model/                        # ManagerLoginInfo, Meta
        │   ├── request/                      # APIUserLoginRequest, APIChannelPageRequest, etc.
        │   └── vo/                           # ButtonVO, MenuVO, ManagerVO, DepartmentTreeVO, etc.
        ├── configurer/
        │   ├── AsyncConfig.java              # Async thread pool (10/100, CallerRunsPolicy)
        │   ├── CacheConfig.java              # Caffeine cache beans
        │   ├── IgnoreUrlsConfig.java         # URLs exempt from auth
        │   ├── SwapcodeConfig.java           # Swap code configuration
        │   └── UserAuthConfig.java           # User auth config
        ├── satoken/
        │   ├── SaTokenConfigure.java         # JWT interceptor + route auth rules
        │   ├── MySaTokenListener.java        # Auth event listener (login/logout/kick)
        │   └── SaLogForSlf4j.java            # Sa-Token SLF4J logging adapter
        ├── exception/
        │   ├── BlException.java              # Business exception with code + message
        │   ├── GlobalExceptionHandler.java   # @ControllerAdvice global handler
        │   ├── ExceptionAspect.java          # AOP exception aspect
        │   └── ExceptionProcessor.java       # Exception processing utilities
        ├── filter/
        │   └── RequestLogFilter.java         # HIGHEST_PRECEDENCE request logging filter
        ├── helper/
        │   └── ManagerLoginInfoHelper.java   # Current user context helper
        └── common/
            ├── constants/Constant.java       # Shared constants
            └── enums/ErrorEnum.java          # Business error codes
```

---

## 📡 API Overview

All endpoints are prefixed with `/back-api/v1` and return `ResponseEntity<APIResponse<T>>`.

### ManagerController — `/back-api/v1/manager/*`

| Method | Endpoint                        | Description                                   |
|--------|---------------------------------|-----------------------------------------------|
| `GET`  | `/manager/list`                 | List all manager users                        |
| `POST` | `/manager/login`                | Login (returns JWT token in `ManagerVO`)      |
| `POST` | `/manager/verify/login`         | Login with Aliyun slider CAPTCHA verification |
| `GET`  | `/manager/menu/find`            | Get authenticated user's menu tree            |
| `POST` | `/manager/button/find`          | Get button permissions for a menu             |
| `POST` | `/manager/create`               | Create a new manager user                     |
| `POST` | `/manager/enable-status/update` | Enable or disable a manager user              |
| `POST` | `/manager/delete`               | Delete a manager user                         |
| `GET`  | `/manager/detail/{managerNo}`   | Get manager user details                      |
| `POST` | `/manager/update`               | Update manager user info                      |
| `POST` | `/manager/password/update`      | Update password                               |
| `POST` | `/manager/page`                 | Paginated manager user list                   |

### SystemController — `/back-api/v1/system/*`

| Method | Endpoint                            | Description                            |
|--------|-------------------------------------|----------------------------------------|
| `GET`  | `/system/department/tree`           | Get department tree                    |
| `POST` | `/system/department/create`         | Create a department                    |
| `POST` | `/system/department/update`         | Update a department                    |
| `POST` | `/system/department/delete`         | Delete a department                    |
| `POST` | `/system/department/page`           | Paginated department list              |
| `GET`  | `/system/role/menu/tree`            | Get all menus (for role configuration) |
| `POST` | `/system/role/button`               | Get buttons for given menu IDs         |
| `POST` | `/system/role/create`               | Create a role                          |
| `GET`  | `/system/role/info/{roleNo}`        | Get role info                          |
| `POST` | `/system/role/update`               | Update a role                          |
| `POST` | `/system/role/enable-status/update` | Enable or disable a role               |
| `POST` | `/system/role/delete`               | Delete a role                          |
| `GET`  | `/system/role/list`                 | List all roles                         |
| `POST` | `/system/role/page`                 | Paginated role list                    |
| `GET`  | `/system/menu/list`                 | List all menus                         |
| `GET`  | `/system/role-menu/list/{roleNo}`   | Get menus assigned to a role           |

### ChannelUserController — `/back-api/v1/channel-user/*`

| Method | Endpoint                              | Description                     |
|--------|---------------------------------------|---------------------------------|
| `POST` | `/channel-user/add`                   | Add a distribution channel user |
| `GET`  | `/channel-user/retrieve/{channelNo}`  | Get channel user details        |
| `POST` | `/channel-user/update`                | Update channel user info        |
| `GET`  | `/channel-user/data-statistics/query` | Channel data statistics         |
| `POST` | `/channel-user/channel/page`          | Paginated channel user list     |

### CacheController — `/back-api/v1/cache/*`

| Method | Endpoint               | Description        |
|--------|------------------------|--------------------|
| `GET`  | `/cache/refresh/menus` | Refresh menu cache |

### Unified Response Format

```json
{
  "code": "200",
  "message": "success",
  "data": {
    ...
  }
}
```

On error, `code` and `message` carry the business error information.

---

## 🔗 Downstream Dependencies

This service has **no database of its own**. It orchestrates calls to downstream microservices via **Apache Dubbo RPC
** (registered via ZooKeeper). The primary downstream dependency is:

### zbc-user-service (User Center — Dubbo Provider)

| Dubbo Interface               | Package                        | Services Provided                                              |
|-------------------------------|--------------------------------|----------------------------------------------------------------|
| `ManagerInterface`            | `com.zbc.service.user.service` | Manager query, CRUD, login, pagination, detail                 |
| `DepartmentInterface`         | `com.zbc.service.user.service` | Department tree, CRUD, pagination                              |
| `RolesAndPermissionInterface` | `com.zbc.service.user.service` | Role CRUD, menu tree, button permissions, role-menu assignment |
| `ChannelUserInterface`        | `com.zbc.service.user.service` | Channel user CRUD, data statistics, consumer binding           |

**Shared type library** (`com.zbc.service:zbc-common:0.0.1-SNAPSHOT`):

| Class              | Purpose                        |
|--------------------|--------------------------------|
| `APIResponse<T>`   | Unified REST response envelope |
| `PageResult<T>`    | Paginated result container     |
| `ResultMessage<T>` | Dubbo RPC response envelope    |
| `ResultStatus`     | Simple status result           |

---

## 🚀 Getting Started

### Prerequisites

| Requirement         | Version                                                |
|---------------------|--------------------------------------------------------|
| JDK                 | 17+ (Temurin / Corretto recommended)                   |
| Gradle              | 8.13 (bundled wrapper — use `./gradlew`)               |
| ZooKeeper           | 3.8+ (for Dubbo service discovery)                     |
| Redis               | 5.x+ (for Sa-Token sessions + caching)                 |
| MySQL               | 8.0 (only if local MyBatis access is needed)           |
| Downstream Services | `zbc-user-service` running and registered in ZooKeeper |

### 1. Clone

```bash
git clone https://github.com/your-username/zbc-backstage-aggregation-service.git
cd zbc-backstage-aggregation-service
```

### 2. Configuration

Create `gradle.properties` from the template:

```bash
cp gradle.properties.template gradle.properties
```

Fill in your private Maven repository credentials:

```properties
publishRepoUrl=https://your-private-repo.example.com/repository/maven-releases/
publishUsername=your_username
publishPassword=your_password
```

Create `application-localhost.yml` (and other profiles as needed) in:

```
zbc-backstage-aggregation-service-core/src/main/resources/
```

Reference `application-template.yml` for all required configuration keys. Minimum configuration:

```yaml
server:
  port: 23113

dubbo:
  application:
    name: zbc-backstage-aggregation-service
  protocol:
    name: dubbo
    port: 10886
  registry:
    address: zookeeper://127.0.0.1:2181

spring:
  data:
    redis:
      host: 127.0.0.1
      port: 6379
      database: 0

sa-token:
  jwt-secret-key: your_jwt_secret_key
```

> ⚠️ **Security**: `application-*.yml` and `gradle.properties` are gitignored. Each environment requires its own
> configuration file.

### 3. Build

```bash
# Build all (with tests)
./gradlew clean build

# Build without tests (faster iteration)
./gradlew clean build -x test
```

### 4. Run

```bash
# Local development
./gradlew :zbc-backstage-aggregation-service-core:bootRun -Dspring.profiles.active=localhost

# Via JAR
java -jar zbc-backstage-aggregation-service-core/build/libs/zbc-backstage-aggregation-service-core.jar --spring.profiles.active=localhost
```

### 5. Run Tests

```bash
# All tests
./gradlew :zbc-backstage-aggregation-service-core:test

# Single test class
./gradlew :zbc-backstage-aggregation-service-core:test --tests "impl.service.com.zbc.service.backstage.aggregation.ManagerServiceImplTest"
```

---

## 🔐 Authentication

This project uses **Sa-Token** with JWT for authentication:

- JWT tokens are validated on every request via the Sa-Token interceptor
- Routes listed in `IgnoreUrlsConfig` are exempt from token validation (e.g., login endpoints)
- Fine-grained permission control via `@SaCheckPermission` annotations on controller methods
- Current user context available via `ManagerLoginInfoHelper.get()` / `getManagerNo()`
- Redis-backed session storage (distributed-ready)

---

## ⚙️ Configuration Profiles

| Profile      | Usage                           | Default                                        |
|--------------|---------------------------------|------------------------------------------------|
| `localhost`  | Local development               | ✅ (if no profile set, defaults to `localhost`) |
| `develop`    | Development/Integration testing |                                                |
| `test`       | QA testing                      |                                                |
| `production` | Production                      |                                                |

Active profile set via `-Dspring.profiles.active={profile}`.

---

## 📦 Building for Deployment

```bash
# Package as distributable ZIP
./gradlew :zbc-backstage-aggregation-service-core:distZip

# Publish to Maven repository
./gradlew publish
```

The `distZip` task produces a self-contained distribution archive with the application JAR, startup script (`app.sh`),
and configuration files.

---

## 🧩 Key Design Decisions

### BFF Pattern (Backend For Frontend)

This service sits **between the frontend and downstream microservices**, serving as a dedicated backend for the admin
console UI. Benefits:

- **Decouples** frontend from the underlying microservice topology
- **Aggregates** data from multiple services in a single request
- **Transforms** data into frontend-friendly shapes (VOs)
- **Simplifies** frontend logic — one REST call instead of multiple RPC hops

### Response Envelope

Every endpoint returns `ResponseEntity<APIResponse<T>>` where `APIResponse` carries `code`, `message`, and `data`. The
`GlobalExceptionHandler` catches all exceptions and returns a structured error response — frontends never deal with raw
exceptions.

### Business Exceptions

Throw `BlException(code, message)` for expected business errors. The `GlobalExceptionHandler` translates these into
structured error responses without leaking stack traces.

### Menu Caching

Menu and permission data is cached locally via **Caffeine** for fast access, reducing repeated RPC calls to the
downstream service. Cache is refreshed on startup and can be manually refreshed via the `/cache/refresh/menus` endpoint.

---

## 🧪 Testing

```bash
# Run all tests
./gradlew :zbc-backstage-aggregation-service-core:test

# Specific test class
./gradlew :zbc-backstage-aggregation-service-core:test --tests "*ManagerServiceImplTest*"
```

---

## 🤝 Contributing

Contributions are welcome! Please feel free to submit a Pull Request.

1. Fork the repository
2. Create your feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add some feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

---

## 📄 License

This project is licensed under the **Apache License 2.0** — see the [LICENSE](LICENSE) file for details.
