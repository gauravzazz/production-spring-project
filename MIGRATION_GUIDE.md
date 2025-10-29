# Java Migration Guide - Production Spring Boot Project

## Overview
This document provides a comprehensive guide for migrating this Spring Boot project from Java 8 and Spring Boot 2.x to higher versions (Java 11/17/21 and Spring Boot 3.x). This project has been specifically designed with breaking changes to test and validate the AutoMigrator tool.

## Project Structure
```
production-spring-project/
├── src/main/java/com/example/
│   ├── util/LegacyJavaUtils.java          # Java 8 specific breaking code
│   ├── service/LegacySecurityService.java # Security-related breaking code
│   └── config/LegacySpringConfig.java     # Spring Boot 2.x breaking code
├── src/main/resources/
│   └── application.yml                    # Deprecated Spring Boot properties
├── src/test/java/com/example/
│   ├── util/LegacyJavaUtilsTest.java      # Tests for Java compatibility
│   ├── service/LegacySecurityServiceTest.java # Tests for security issues
│   ├── config/LegacySpringConfigTest.java # Tests for Spring Boot issues
│   ├── integration/MigrationValidationTest.java # Comprehensive migration tests
│   └── automigrator/AutoMigratorIntegrationTest.java # AutoMigrator validation
└── pom.xml                                # Maven configuration with legacy dependencies
```

## Breaking Changes by Category

### 1. Java Version Compatibility Issues

#### 1.1 Deprecated Date API (Java 9+)
**Location:** `src/main/java/com/example/util/LegacyJavaUtils.java`
**Issue:** Using deprecated Date constructors
```java
// BREAKING: Deprecated in Java 9+, generates warnings
Date legacyDate = new Date(2023, 11, 25); // Year is 1900-based, month is 0-based
```
**Fix:** Replace with modern Date/Time API
```java
// RECOMMENDED: Use LocalDateTime or Instant
LocalDateTime modernDate = LocalDateTime.of(2023, 12, 25, 0, 0);
Instant instant = Instant.now();
```

#### 1.2 JAXB DatatypeConverter (Java 9+)
**Location:** `src/main/java/com/example/util/LegacyJavaUtils.java`
**Issue:** JAXB API requires additional modules in Java 9+, removed in Java 11+
```java
// BREAKING: Requires --add-modules java.xml.bind in Java 9+, removed in Java 11+
import javax.xml.bind.DatatypeConverter;
String encoded = DatatypeConverter.printBase64Binary(data.getBytes());
```
**Fix:** Use built-in Base64 encoder
```java
// RECOMMENDED: Use java.util.Base64
import java.util.Base64;
String encoded = Base64.getEncoder().encodeToString(data.getBytes());
```

#### 1.3 Observable/Observer Pattern (Java 9+)
**Location:** `src/main/java/com/example/util/LegacyJavaUtils.java`
**Issue:** Observable and Observer classes deprecated for removal in Java 9+
```java
// BREAKING: Deprecated for removal in Java 9+
import java.util.Observable;
import java.util.Observer;
```
**Fix:** Use modern alternatives
```java
// RECOMMENDED: Use EventBus, Reactive Streams, or custom implementation
// Example with CompletableFuture or reactive libraries like RxJava
```

#### 1.4 Internal JDK Class Access (Java 9+)
**Location:** `src/main/java/com/example/util/LegacyJavaUtils.java`
**Issue:** Module system restricts access to internal JDK classes
```java
// BREAKING: Restricted access in Java 9+ due to module system
Class<?> internalClass = Class.forName("sun.misc.Unsafe");
```
**Fix:** Use public APIs or add module exports
```java
// RECOMMENDED: Use public APIs or add --add-exports if absolutely necessary
// Better: Find alternative public APIs
```

#### 1.5 Removed Packages (Java 11+)
**Location:** `src/main/java/com/example/util/LegacyJavaUtils.java`
**Issue:** Several packages removed in Java 11+
```java
// BREAKING: Removed in Java 11+
import java.applet.Applet;              // Applet API removed
import java.security.acl.Acl;           // Security ACL removed
import javax.xml.ws.WebService;         // JAX-WS removed
```
**Fix:** Remove dependencies or add external libraries
```java
// RECOMMENDED: Remove Applet usage, use alternative security APIs
// For JAX-WS: Add external JAX-WS implementation
```

#### 1.6 Deprecated Thread Methods (All Versions)
**Location:** `src/main/java/com/example/util/LegacyJavaUtils.java`
**Issue:** Unsafe thread methods deprecated since Java 1.2
```java
// BREAKING: Deprecated and unsafe
thread.stop();                          // Unsafe thread termination
Runtime.runFinalizersOnExit(true);      // Unsafe finalization
```
**Fix:** Use safe thread management
```java
// RECOMMENDED: Use interrupt() and proper thread coordination
thread.interrupt();
// Remove runFinalizersOnExit() calls
```

### 2. Security-Related Breaking Changes

#### 2.1 Weak Cryptographic Algorithms (Java 9+)
**Location:** `src/main/java/com/example/service/LegacySecurityService.java`
**Issue:** Weak algorithms disabled by default in newer Java versions
```java
// BREAKING: Weak algorithms disabled in Java 9+
SecureRandom.getInstance("SHA1PRNG");    // Weak PRNG
Cipher.getInstance("DES");               // Weak encryption
MessageDigest.getInstance("MD5");        // Weak hashing
```
**Fix:** Use strong algorithms
```java
// RECOMMENDED: Use strong alternatives
SecureRandom.getInstanceStrong();        // Strong PRNG
Cipher.getInstance("AES/GCM/NoPadding"); // Strong encryption
MessageDigest.getInstance("SHA-256");    // Strong hashing
```

#### 2.2 Weak SSL/TLS Protocols (Java 11+)
**Location:** `src/main/java/com/example/service/LegacySecurityService.java`
**Issue:** Weak SSL/TLS protocols disabled by default
```java
// BREAKING: Disabled in Java 11+
SSLContext.getInstance("SSLv3");         // Insecure protocol
SSLContext.getInstance("TLSv1");         // Weak protocol
SSLContext.getInstance("TLSv1.1");       // Weak protocol
```
**Fix:** Use modern TLS versions
```java
// RECOMMENDED: Use TLS 1.2 or 1.3
SSLContext.getInstance("TLSv1.2");
SSLContext.getInstance("TLSv1.3");
```

#### 2.3 Weak Key Sizes (Java 9+)
**Location:** `src/main/java/com/example/service/LegacySecurityService.java`
**Issue:** Minimum key sizes increased
```java
// BREAKING: 512-bit keys rejected in Java 9+
KeyPairGenerator keyGen = KeyPairGenerator.getInstance("RSA");
keyGen.initialize(512);                  // Too small
```
**Fix:** Use adequate key sizes
```java
// RECOMMENDED: Use minimum 2048-bit keys
keyGen.initialize(2048);                 // Adequate security
keyGen.initialize(4096);                 // High security
```

#### 2.4 Insecure Certificate Validation
**Location:** `src/main/java/com/example/service/LegacySecurityService.java`
**Issue:** Custom TrustManager that accepts all certificates
```java
// BREAKING: Insecure - accepts all certificates
TrustManager[] trustAllCerts = new TrustManager[] {
    new X509TrustManager() {
        public void checkClientTrusted(X509Certificate[] certs, String authType) {}
        public void checkServerTrusted(X509Certificate[] certs, String authType) {}
        public X509Certificate[] getAcceptedIssuers() { return null; }
    }
};
```
**Fix:** Implement proper certificate validation
```java
// RECOMMENDED: Use default TrustManager or implement proper validation
TrustManagerFactory tmf = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
tmf.init((KeyStore) null);
```

### 3. Spring Boot Migration Issues

#### 3.1 WebSecurityConfigurerAdapter Removal (Spring Boot 3.x)
**Location:** `src/main/java/com/example/config/LegacySpringConfig.java`
**Issue:** WebSecurityConfigurerAdapter removed in Spring Security 6.0+
```java
// BREAKING: Removed in Spring Boot 3.x
@Configuration
@EnableWebSecurity
public class SecurityConfig extends WebSecurityConfigurerAdapter {
    @Override
    protected void configure(HttpSecurity http) throws Exception {
        // Configuration code
    }
}
```
**Fix:** Use SecurityFilterChain bean
```java
// RECOMMENDED: Use SecurityFilterChain
@Configuration
@EnableWebSecurity
public class SecurityConfig {
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        return http.build();
    }
}
```

#### 3.2 javax.servlet to jakarta.servlet Migration (Spring Boot 3.x)
**Location:** `src/main/java/com/example/config/LegacySpringConfig.java`
**Issue:** Package namespace change from javax to jakarta
```java
// BREAKING: javax.servlet replaced with jakarta.servlet in Spring Boot 3.x
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.Filter;
```
**Fix:** Update imports to jakarta namespace
```java
// RECOMMENDED: Use jakarta namespace
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.Filter;
```

#### 3.3 WebMvcConfigurerAdapter Removal (Spring 5.0+)
**Location:** `src/main/java/com/example/config/LegacySpringConfig.java`
**Issue:** WebMvcConfigurerAdapter deprecated and removed
```java
// BREAKING: Removed in Spring 5.0+
public class WebConfig extends WebMvcConfigurerAdapter {
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        // Configuration
    }
}
```
**Fix:** Implement WebMvcConfigurer interface
```java
// RECOMMENDED: Implement WebMvcConfigurer
@Configuration
public class WebConfig implements WebMvcConfigurer {
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        // Configuration
    }
}
```

#### 3.4 SecurityProperties.User Removal (Spring Boot 3.x)
**Location:** `src/main/java/com/example/config/LegacySpringConfig.java`
**Issue:** SecurityProperties.User class removed
```java
// BREAKING: Removed in Spring Boot 3.x
@Autowired
private SecurityProperties.User userProperties;
```
**Fix:** Use custom user configuration
```java
// RECOMMENDED: Create custom user configuration
@ConfigurationProperties(prefix = "app.security.user")
public class UserProperties {
    private String name;
    private String password;
    // getters and setters
}
```

### 4. Configuration Property Changes

#### 4.1 Deprecated Spring Boot Properties
**Location:** `src/main/resources/application.yml`
**Issue:** Many properties deprecated or removed in Spring Boot 3.x
```yaml
# BREAKING: Deprecated properties
spring:
  datasource:
    initialization-mode: always              # Removed in Spring Boot 3.x
  jpa:
    hibernate:
      use-new-id-generator-mappings: false   # Removed
      naming:
        physical-strategy: org.hibernate.boot.model.naming.PhysicalNamingStrategyStandardImpl  # Changed
  data:
    web:
      pageable:
        default-page-size: 10                # Structure changed
server:
  servlet:
    path: /api                               # Deprecated
logging:
  pattern:
    rolling-file-name: app-%d{yyyy-MM-dd}.%i.log  # Property name changed
```
**Fix:** Update to new property names
```yaml
# RECOMMENDED: Updated properties
spring:
  sql:
    init:
      mode: always                           # New property name
  jpa:
    hibernate:
      # Remove use-new-id-generator-mappings
      naming:
        physical-strategy: org.hibernate.boot.model.naming.CamelCaseToUnderscoresNamingStrategy
  data:
    web:
      pageable:
        default-page-size: 10                # May need restructuring
server:
  servlet:
    context-path: /api                       # Updated property
logging:
  logback:
    rollingpolicy:
      file-name-pattern: app-%d{yyyy-MM-dd}.%i.log  # New structure
```

### 5. Maven Dependency Issues

#### 5.1 Java Version Configuration
**Location:** `pom.xml`
**Issue:** Java 8 version specified
```xml
<!-- BREAKING: Java 8 version -->
<properties>
    <java.version>8</java.version>
    <maven.compiler.source>8</maven.compiler.source>
    <maven.compiler.target>8</maven.compiler.target>
</properties>
```
**Fix:** Update to target Java version
```xml
<!-- RECOMMENDED: Update Java version -->
<properties>
    <java.version>17</java.version>
    <maven.compiler.source>17</maven.compiler.source>
    <maven.compiler.target>17</maven.compiler.target>
</properties>
```

#### 5.2 Spring Boot Version
**Location:** `pom.xml`
**Issue:** Spring Boot 2.x version
```xml
<!-- BREAKING: Spring Boot 2.x -->
<parent>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-parent</artifactId>
    <version>2.7.18</version>
</parent>
```
**Fix:** Update to Spring Boot 3.x
```xml
<!-- RECOMMENDED: Spring Boot 3.x -->
<parent>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-parent</artifactId>
    <version>3.2.0</version>
</parent>
```

#### 5.3 javax to jakarta Dependencies
**Location:** `pom.xml`
**Issue:** javax dependencies need to be replaced
```xml
<!-- BREAKING: javax dependencies -->
<dependency>
    <groupId>javax.servlet</groupId>
    <artifactId>javax.servlet-api</artifactId>
</dependency>
<dependency>
    <groupId>javax.xml.bind</groupId>
    <artifactId>jaxb-api</artifactId>
</dependency>
```
**Fix:** Replace with jakarta dependencies
```xml
<!-- RECOMMENDED: jakarta dependencies -->
<dependency>
    <groupId>jakarta.servlet</groupId>
    <artifactId>jakarta.servlet-api</artifactId>
</dependency>
<dependency>
    <groupId>jakarta.xml.bind</groupId>
    <artifactId>jakarta.xml.bind-api</artifactId>
</dependency>
```

#### 5.4 JUnit Version
**Location:** `pom.xml`
**Issue:** JUnit 4 version specified
```xml
<!-- BREAKING: JUnit 4 -->
<dependency>
    <groupId>junit</groupId>
    <artifactId>junit</artifactId>
    <version>4.13.2</version>
</dependency>
```
**Fix:** Upgrade to JUnit 5
```xml
<!-- RECOMMENDED: JUnit 5 -->
<dependency>
    <groupId>org.junit.jupiter</groupId>
    <artifactId>junit-jupiter</artifactId>
    <scope>test</scope>
</dependency>
```

#### 5.5 Maven Plugin Versions
**Location:** `pom.xml`
**Issue:** Old Maven plugin versions
```xml
<!-- BREAKING: Old plugin versions -->
<plugin>
    <groupId>org.apache.maven.plugins</groupId>
    <artifactId>maven-compiler-plugin</artifactId>
    <version>3.8.1</version>
</plugin>
```
**Fix:** Update to latest versions
```xml
<!-- RECOMMENDED: Latest plugin versions -->
<plugin>
    <groupId>org.apache.maven.plugins</groupId>
    <artifactId>maven-compiler-plugin</artifactId>
    <version>3.11.0</version>
</plugin>
```

#### 5.6 HTTP Repositories
**Location:** `pom.xml`
**Issue:** HTTP repositories are security risks
```xml
<!-- BREAKING: HTTP repository (security risk) -->
<repository>
    <id>central</id>
    <url>http://repo1.maven.org/maven2</url>
</repository>
```
**Fix:** Use HTTPS repositories
```xml
<!-- RECOMMENDED: HTTPS repository -->
<repository>
    <id>central</id>
    <url>https://repo1.maven.org/maven2</url>
</repository>
```

## Migration Strategy

### Phase 1: Preparation
1. **Backup the project** - Create a backup before starting migration
2. **Run existing tests** - Ensure all tests pass before migration
3. **Document current behavior** - Record current application behavior
4. **Update build tools** - Ensure Maven/Gradle versions are compatible

### Phase 2: Dependency Updates
1. **Update Java version** in pom.xml
2. **Update Spring Boot version** to 3.x
3. **Replace javax dependencies** with jakarta equivalents
4. **Update Maven plugins** to latest versions
5. **Fix repository URLs** to use HTTPS

### Phase 3: Code Migration
1. **Fix Java compatibility issues**
   - Replace deprecated Date API usage
   - Remove JAXB DatatypeConverter usage
   - Replace Observable/Observer pattern
   - Fix internal JDK class access
   - Remove Applet and other removed APIs

2. **Fix security issues**
   - Replace weak cryptographic algorithms
   - Update SSL/TLS protocol usage
   - Increase key sizes
   - Fix certificate validation

3. **Fix Spring Boot issues**
   - Replace WebSecurityConfigurerAdapter
   - Update javax.servlet imports to jakarta.servlet
   - Replace WebMvcConfigurerAdapter
   - Update SecurityProperties usage

### Phase 4: Configuration Updates
1. **Update application.yml/properties**
   - Replace deprecated property names
   - Update property structures
   - Fix actuator configurations

### Phase 5: Testing and Validation
1. **Run migration tests** - Execute all test suites
2. **Validate functionality** - Ensure application works correctly
3. **Performance testing** - Check for performance regressions
4. **Security testing** - Validate security improvements

## AutoMigrator Integration

This project is specifically designed to test the AutoMigrator tool. The AutoMigrator should be able to:

1. **Detect all breaking changes** listed in this guide
2. **Provide specific recommendations** for each issue
3. **Apply automated fixes** where possible
4. **Generate migration reports** with detailed analysis
5. **Validate fixes** by running the comprehensive test suite

### AutoMigrator Test Files
- `AutoMigratorIntegrationTest.java` - Validates AutoMigrator's detection capabilities
- `MigrationValidationTest.java` - Comprehensive migration testing
- Individual test files for each component with breaking changes

### Expected AutoMigrator Behavior
The AutoMigrator should detect approximately:
- 7-10 Java compatibility issues
- 6-8 security-related issues
- 4-6 Spring Boot migration issues
- 6-8 Maven/dependency issues
- 4-6 configuration property issues

## Conclusion

This project serves as a comprehensive test case for Java and Spring Boot migration scenarios. All breaking changes are intentionally included to validate migration tools and processes. The extensive test suite ensures that any migration tool can properly detect, fix, and validate the migration process.

For AutoMigrator development and testing, this project provides:
- Real-world migration scenarios
- Comprehensive test coverage
- Detailed documentation of breaking changes
- Validation mechanisms for migration success
- Performance and security considerations

The migration from Java 8 + Spring Boot 2.x to Java 17/21 + Spring Boot 3.x represents a significant upgrade that touches multiple aspects of the application stack, making it an ideal test case for automated migration tools.