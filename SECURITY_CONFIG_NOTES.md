# Security Configuration Notes

## Migration from @PreAuthorize to SecurityConfig

The authorization rules have been moved from `@PreAuthorize` annotations on controller methods to centralized configuration in `SecurityConfig.java`.

### Benefits of This Approach

1. **Centralized Security** - All security rules are in one place, making it easier to audit and maintain
2. **Separation of Concerns** - Controllers focus on business logic, not security
3. **Easier Testing** - Security configuration can be tested independently
4. **Better Performance** - No need for method-level security proxying

## Security Rules

All rules are now defined in `SecurityConfig.securityFilterChain()`:

### Public Endpoints (No Authentication)
```java
.requestMatchers("/api/public/**").permitAll()
```

### Secured Endpoints (Role-Based Access)

**GET Operations - Accessible by USER, MANAGER, ADMIN:**
```java
.requestMatchers(HttpMethod.GET, "/api/secured/messages").hasAnyRole("USER", "MANAGER", "ADMIN")
.requestMatchers(HttpMethod.GET, "/api/secured/messages/**").hasAnyRole("USER", "MANAGER", "ADMIN")
```

**POST Operations - Accessible by MANAGER, ADMIN:**
```java
.requestMatchers(HttpMethod.POST, "/api/secured/messages").hasAnyRole("MANAGER", "ADMIN")
```

**DELETE Operations - Accessible by ADMIN only:**
```java
.requestMatchers(HttpMethod.DELETE, "/api/secured/messages/**").hasRole("ADMIN")
```

**Admin-Only Endpoint:**
```java
.requestMatchers("/api/secured/admin-only").hasRole("ADMIN")
```

**Manager-Only Endpoint:**
```java
.requestMatchers("/api/secured/manager-only").hasRole("MANAGER")
```

## Testing with Spring Security

### Important: Use MockMvc with Spring Security Configurers

When testing secured endpoints with RestTestClient, you must build MockMvc with Spring Security configurers:

```java
@BeforeEach
void setUp() {
    MockMvc mockMvc = MockMvcBuilders
            .webAppContextSetup(webApplicationContext)
            .apply(springSecurity())  // Critical for @WithMockUser to work!
            .build();

    restTestClient = RestTestClient.bindTo(mockMvc).build();
}
```

### Why This Is Necessary

- `@WithMockUser` annotations only work when Spring Security's test infrastructure is properly configured
- The `springSecurity()` configurer adds Spring Security's filter chain to MockMvc
- Without this, security rules are not enforced in tests

### Testing Patterns

**Using @WithMockUser:**
```java
@Test
@WithMockUser(username = "admin", roles = {"ADMIN"})
void shouldAllowAdminAccess() {
    restTestClient.get()
        .uri("/api/secured/admin-only")
        .exchange()
        .expectStatus().isOk();
}
```

**Using Basic Auth Headers:**
```java
@Test
void testWithBasicAuth() {
    String auth = Base64.getEncoder().encodeToString("admin:password".getBytes());

    restTestClient.get()
        .uri("/api/secured/admin-only")
        .header(HttpHeaders.AUTHORIZATION, "Basic " + auth)
        .exchange()
        .expectStatus().isOk();
}
```

**Testing Unauthorized Access:**
```java
@Test
void shouldDenyAccessWithoutAuth() {
    restTestClient.get()
        .uri("/api/secured/messages")
        .exchange()
        .expectStatus().isUnauthorized();
}
```

**Testing Forbidden Access (Wrong Role):**
```java
@Test
@WithMockUser(username = "user", roles = {"USER"})
void shouldDenyUserFromAdminEndpoint() {
    restTestClient.get()
        .uri("/api/secured/admin-only")
        .exchange()
        .expectStatus().isForbidden();
}
```

## Configuration Removed

The following annotations/configurations are no longer needed:

- ~~`@EnableMethodSecurity`~~ - No longer using method-level security
- ~~`@PreAuthorize`~~ - All authorization rules moved to SecurityConfig
- ~~`import org.springframework.security.access.prepost.PreAuthorize`~~ - Not needed in controllers

## User Credentials

The application uses in-memory authentication with three users:

| Username | Password | Role    |
|----------|----------|---------|
| user     | password | USER    |
| manager  | password | MANAGER |
| admin    | password | ADMIN   |

## Test Results

All 26 tests pass:
- PublicControllerTest: 6 tests
- PublicControllerMvcTest: 2 tests
- PublicControllerIntegrationTest: 2 tests
- SecuredControllerTest: 11 tests (using @WithMockUser)
- SecuredControllerWithBasicAuthTest: 5 tests (using Basic Auth headers)

## Key Takeaways

1. Centralizing security in `SecurityConfig` is a best practice
2. When testing with RestTestClient, always use `MockMvcBuilders` with `.apply(springSecurity())`
3. `@WithMockUser` only works when MockMvc is properly configured with Spring Security
4. HTTP method-specific matchers (`HttpMethod.GET`, `HttpMethod.POST`, etc.) provide fine-grained control
5. Use `.hasRole()` for single role and `.hasAnyRole()` for multiple roles
