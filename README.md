# RestTestClient Demo Application

This project demonstrates Spring Framework 7's new **RestTestClient** feature for testing REST APIs with both public and secured endpoints.

## Overview

The application showcases:
- **Public API** (`/api/public/**`) - No authentication required
- **Secured API** (`/api/secured/**`) - Role-based authentication (USER, MANAGER, ADMIN)
- **Centralized Security Configuration** - Authorization rules defined in `SecurityConfig.java` (not controller annotations)
- **Comprehensive testing** using RestTestClient with different binding strategies

## Project Structure

```
src/main/java/com/example/demo/
├── RestTestClientDemoApplication.java   # Main application
├── config/
│   └── SecurityConfig.java              # Spring Security configuration
├── controller/
│   ├── PublicController.java            # Public endpoints
│   └── SecuredController.java           # Secured endpoints with roles
└── model/
    └── Message.java                      # Domain model

src/test/java/com/example/demo/controller/
├── PublicControllerTest.java                    # Unit tests (bindToController)
├── PublicControllerMvcTest.java                 # MVC tests (bindToMockMvc)
├── PublicControllerIntegrationTest.java         # Integration tests (bindToApplicationContext)
├── SecuredControllerTest.java                   # Security tests with @WithMockUser
└── SecuredControllerWithBasicAuthTest.java      # Security tests with Basic Auth headers
```

## API Endpoints

### Public Endpoints (No Authentication)

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/public/messages` | Get all public messages |
| GET | `/api/public/messages/{id}` | Get message by ID |
| POST | `/api/public/messages` | Create new message |
| GET | `/api/public/health` | Health check |

### Secured Endpoints (Authentication Required)

| Method | Endpoint | Required Role | Description |
|--------|----------|---------------|-------------|
| GET | `/api/secured/messages` | USER, MANAGER, ADMIN | Get all secure messages |
| GET | `/api/secured/messages/{id}` | USER, MANAGER, ADMIN | Get secure message by ID |
| POST | `/api/secured/messages` | MANAGER, ADMIN | Create secure message |
| DELETE | `/api/secured/messages/{id}` | ADMIN | Delete secure message |
| GET | `/api/secured/admin-only` | ADMIN | Admin-only endpoint |
| GET | `/api/secured/manager-only` | MANAGER | Manager-only endpoint |

## User Credentials

The application uses in-memory authentication with three users:

| Username | Password | Role |
|----------|----------|------|
| user | password | USER |
| manager | password | MANAGER |
| admin | password | ADMIN |

## RestTestClient Testing Strategies

This project demonstrates multiple RestTestClient binding approaches:

### 1. **bindToController** (Unit Tests)
- Tests controller in isolation
- Fastest execution
- See: `PublicControllerTest.java`

```java
RestTestClient client = RestTestClient.bindToController(controller).build();
```

### 2. **bindToMockMvc** (MVC Tests)
- Tests with Spring MVC features
- Includes validation and security
- See: `PublicControllerMvcTest.java`

```java
RestTestClient client = RestTestClient.bindToMockMvc(mockMvc).build();
```

### 3. **bindToApplicationContext** (Integration Tests)
- Tests full application with real services
- No actual HTTP server
- See: `PublicControllerIntegrationTest.java`, `SecuredControllerTest.java`

```java
RestTestClient client = RestTestClient.bindToApplicationContext(context).build();
```

## Testing Secured Endpoints

**Important:** When testing with `@WithMockUser`, you must configure MockMvc with Spring Security:

```java
@BeforeEach
void setUp() {
    MockMvc mockMvc = MockMvcBuilders
            .webAppContextSetup(webApplicationContext)
            .apply(springSecurity())  // Required for @WithMockUser!
            .build();

    restTestClient = RestTestClient.bindTo(mockMvc).build();
}
```

### Using @WithMockUser

```java
@Test
@WithMockUser(username = "user", roles = {"USER"})
void shouldAllowUserRoleToGetMessages() {
    restTestClient.get()
        .uri("/api/secured/messages")
        .exchange()
        .expectStatus().isOk();
}
```

### Using Basic Auth Headers

```java
@Test
void shouldAuthenticateWithBasicAuth() {
    restTestClient.get()
        .uri("/api/secured/messages")
        .header(HttpHeaders.AUTHORIZATION, "Basic " + base64Credentials)
        .exchange()
        .expectStatus().isOk();
}
```

## Running the Application

### Build and Run
```bash
# Windows
mvnw.cmd clean install
mvnw.cmd spring-boot:run

# Linux/Mac
./mvnw clean install
./mvnw spring-boot:run
```

### Run Tests
```bash
# Windows
mvnw.cmd test

# Linux/Mac
./mvnw test
```

**Note**: Some tests may have state management issues when run together. Tests are marked with `@DirtiesContext` to reset application context between tests.

### Access the Application
```bash
# Public endpoint (no auth required)
curl http://localhost:8080/api/public/messages

# Secured endpoint (auth required)
curl -u user:password http://localhost:8080/api/secured/messages

# Admin-only endpoint
curl -u admin:password http://localhost:8080/api/secured/admin-only
```

## Key Features Demonstrated

1. **RestTestClient Assertions**
   - Status code validation (`.expectStatus()`)
   - Header validation (`.expectHeader()`)
   - JSON path assertions (`.jsonPath()`)
   - Response body decoding

2. **Security Testing**
   - Role-based access control
   - Authentication testing
   - Authorization testing
   - Multiple authentication methods

3. **Test Patterns**
   - Unit testing controllers
   - Integration testing with full context
   - MVC testing with MockMvc
   - Security context testing

## Dependencies

- Spring Boot 4.0.0 (includes Spring Framework 7)
- Spring Web
- Spring Security
- Spring Boot Test (includes RestTestClient)
- Spring Security Test

## Important Notes

### RestTestClient Package
The correct import for RestTestClient in Spring Framework 7 is:
```java
import org.springframework.test.web.servlet.client.RestTestClient;
```

### Request Body Method
Use `.body(object)` instead of `.bodyValue(object)` for setting request bodies:
```java
restTestClient.post()
    .uri("/api/endpoint")
    .contentType(MediaType.APPLICATION_JSON)
    .body(myObject)  // Correct method
    .exchange();
```

### Application Context in Tests
When using `bindToApplicationContext()`, inject `WebApplicationContext` not `ApplicationContext`:
```java
@Autowired
private WebApplicationContext webApplicationContext;  // Correct type

RestTestClient client = RestTestClient.bindToApplicationContext(webApplicationContext).build();
```

## References

- [Spring RestTestClient Documentation](https://docs.spring.io/spring-framework/reference/testing/resttestclient.html)
- [Dan Vega's RestTestClient Guide](https://www.danvega.dev/blog/spring-framework-7-rest-test-client)
- [Reference Example Repository](https://github.com/danvega/rest-test-client)
- [Spring Security Testing](https://docs.spring.io/spring-security/reference/servlet/test/index.html)
- [RestTestClient JavaDoc](https://docs.spring.io/spring-framework/docs/current/javadoc-api/org/springframework/test/web/servlet/client/RestTestClient.html)

## License

This is a demo project for educational purposes.
