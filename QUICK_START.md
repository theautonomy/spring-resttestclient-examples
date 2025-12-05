# Quick Start Guide

## What is RestTestClient?

RestTestClient is Spring Framework 7's new HTTP testing client that provides a modern, fluent API for testing REST APIs. It replaces the older TestRestTemplate and provides better integration with Spring's testing infrastructure.

## Key Concepts

### 1. Three Binding Strategies

**bindToController** - Unit testing specific controllers
```java
RestTestClient client = RestTestClient.bindToController(controller).build();
```

**bindTo(MockMvc)** - Testing with Spring MVC infrastructure
```java
MockMvc mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
RestTestClient client = RestTestClient.bindTo(mockMvc).build();
```

**bindToApplicationContext** - Full integration testing
```java
RestTestClient client = RestTestClient.bindToApplicationContext(webAppContext).build();
```

### 2. Making Requests

```java
restTestClient.get()
    .uri("/api/endpoint")
    .exchange()
    .expectStatus().isOk()
    .expectBody()
    .jsonPath("$.field").isEqualTo("value");
```

### 3. Testing with Security

**Using @WithMockUser**
```java
@Test
@WithMockUser(username = "admin", roles = {"ADMIN"})
void testAdminEndpoint() {
    restTestClient.get()
        .uri("/api/admin/endpoint")
        .exchange()
        .expectStatus().isOk();
}
```

**Using Basic Auth Headers**
```java
@Test
void testWithBasicAuth() {
    String auth = Base64.getEncoder().encodeToString("user:password".getBytes());

    restTestClient.get()
        .uri("/api/secured/endpoint")
        .header(HttpHeaders.AUTHORIZATION, "Basic " + auth)
        .exchange()
        .expectStatus().isOk();
}
```

## Running the Demo

1. **Build the project**
   ```bash
   ./mvnw clean install
   ```

2. **Run tests**
   ```bash
   ./mvnw test
   ```

3. **Start the application**
   ```bash
   ./mvnw spring-boot:run
   ```

4. **Test endpoints manually**
   ```bash
   # Public endpoint
   curl http://localhost:8080/api/public/messages

   # Secured endpoint
   curl -u user:password http://localhost:8080/api/secured/messages
   ```

## Common Patterns

### POST with JSON Body
```java
Message message = new Message(null, "content", "author");

restTestClient.post()
    .uri("/api/messages")
    .contentType(MediaType.APPLICATION_JSON)
    .body(message)
    .exchange()
    .expectStatus().isCreated();
```

### Extracting Response Body
```java
Message result = restTestClient.get()
    .uri("/api/messages/1")
    .exchange()
    .expectStatus().isOk()
    .expectBody(Message.class)
    .returnResult()
    .getResponseBody();
```

### Multiple Assertions
```java
restTestClient.get()
    .uri("/api/messages")
    .exchange()
    .expectStatus().isOk()
    .expectHeader().contentType(MediaType.APPLICATION_JSON)
    .expectBody()
    .jsonPath("$").isArray()
    .jsonPath("$[0].id").exists()
    .jsonPath("$[0].content").isNotEmpty();
```

## Troubleshooting

### ImportError: Cannot find symbol RestTestClient
Make sure you're importing from the correct package:
```java
import org.springframework.test.web.servlet.client.RestTestClient;
```

### Context Type Mismatch
Use `WebApplicationContext` not `ApplicationContext`:
```java
@Autowired
private WebApplicationContext webApplicationContext;
```

### Method not found: bodyValue
Use `.body()` instead of `.bodyValue()`:
```java
.body(requestObject)  // Correct
.bodyValue(requestObject)  // Wrong - this is WebTestClient API
```

## Project Structure

```
src/main/java/com/example/demo/
├── controller/
│   ├── PublicController.java      # No authentication required
│   └── SecuredController.java     # Role-based access control
├── model/
│   └── Message.java                # Domain model
└── config/
    └── SecurityConfig.java         # Security configuration

src/test/java/com/example/demo/controller/
├── PublicControllerTest.java                   # bindToController examples
├── PublicControllerMvcTest.java                # bindTo(MockMvc) examples
├── PublicControllerIntegrationTest.java        # bindToApplicationContext examples
├── SecuredControllerTest.java                  # @WithMockUser examples
└── SecuredControllerWithBasicAuthTest.java     # Basic Auth examples
```

## Next Steps

1. Explore the test classes to see different RestTestClient usage patterns
2. Try modifying the controllers to add new endpoints
3. Write new tests using different binding strategies
4. Experiment with different security configurations

## Learn More

- [Official Spring RestTestClient Documentation](https://docs.spring.io/spring-framework/reference/testing/resttestclient.html)
- [Spring Framework 7 Release Notes](https://github.com/spring-projects/spring-framework/wiki/Spring-Framework-7.0-Release-Notes)
- [Dan Vega's RestTestClient Tutorial](https://www.danvega.dev/blog/spring-framework-7-rest-test-client)
