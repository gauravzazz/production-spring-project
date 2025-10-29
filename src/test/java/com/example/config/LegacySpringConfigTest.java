package com.example.config;

import org.junit.Test;
import org.junit.Before;
import org.junit.After;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.test.context.TestPropertySource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.web.server.LocalServerPort;

import static org.junit.Assert.*;
import static org.hamcrest.CoreMatchers.*;

/**
 * Test cases for LegacySpringConfig - These tests validate Spring Boot 2.x specific code
 * that will break when migrating to Spring Boot 3.x.
 * 
 * BREAKING CHANGES TESTED:
 * - Spring Boot 3.x: WebSecurityConfigurerAdapter removal
 * - Spring Boot 3.x: javax.servlet -> jakarta.servlet package migration
 * - Spring Boot 3.x: SecurityProperties.User removal
 * - Spring Boot 3.x: Various deprecated configuration properties
 * - Spring Boot 3.x: Changed actuator endpoints and security configurations
 * - Spring Boot 3.x: Spring Data and JPA configuration changes
 */
@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestPropertySource(properties = {
    "spring.datasource.initialization-mode=always",
    "spring.jpa.hibernate.use-new-id-generator-mappings=false",
    "spring.jpa.hibernate.naming.physical-strategy=org.hibernate.boot.model.naming.PhysicalNamingStrategyStandardImpl",
    "spring.data.web.pageable.default-page-size=10",
    "server.servlet.path=/api",
    "logging.pattern.rolling-file-name=app-%d{yyyy-MM-dd}.%i.log",
    "management.endpoints.web.exposure.include=health,info,metrics"
})
public class LegacySpringConfigTest {

    @Autowired
    private ApplicationContext applicationContext;

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    private String baseUrl;

    @Before
    public void setUp() {
        baseUrl = "http://localhost:" + port;
    }

    @After
    public void tearDown() {
        // Cleanup if needed
    }

    /**
     * Test that Spring Boot 2.x configuration loads successfully
     * BREAKS IN: Spring Boot 3.x (various configuration properties removed/changed)
     */
    @Test
    public void testSpringBoot2ConfigurationLoads() {
        assertNotNull("Application context should be loaded", applicationContext);
        // Note: isActive() method is not available in Spring Boot 2.x ApplicationContext
        // Using a different check for context validity
        assertTrue("Context should have beans", applicationContext.getBeanDefinitionCount() > 0);
        
        // Test that our legacy configuration beans are present
        try {
            LegacySpringConfig config = applicationContext.getBean(LegacySpringConfig.class);
            assertNotNull("LegacySpringConfig bean should be present", config);
        } catch (Exception e) {
            fail("LegacySpringConfig should be available in Spring Boot 2.x: " + e.getMessage());
        }
    }

    /**
     * Test WebSecurityConfigurerAdapter usage
     * BREAKS IN: Spring Boot 3.x (WebSecurityConfigurerAdapter removed)
     */
    @Test
    public void testWebSecurityConfigurerAdapter() {
        try {
            // Check if our security configuration is working
            // In Spring Boot 2.x, WebSecurityConfigurerAdapter should work
            // In Spring Boot 3.x, this will fail as the class is removed
            
            Object securityConfig = applicationContext.getBean("legacySecurityConfig");
            assertNotNull("Security config should be present", securityConfig);
            
            // Verify it's using the deprecated WebSecurityConfigurerAdapter
            Class<?> configClass = securityConfig.getClass();
            Class<?> superClass = configClass.getSuperclass();
            
            // This will work in Spring Boot 2.x but fail in 3.x
            assertTrue("Should extend WebSecurityConfigurerAdapter", 
                      superClass.getSimpleName().contains("WebSecurityConfigurerAdapter"));
                      
        } catch (Exception e) {
            // Expected to fail in Spring Boot 3.x
            System.out.println("EXPECTED FAILURE in Spring Boot 3.x: " + e.getMessage());
            assertTrue("Should be WebSecurityConfigurerAdapter related", 
                      e.getMessage().contains("WebSecurityConfigurerAdapter") ||
                      e.getMessage().contains("NoSuchBeanDefinitionException"));
        }
    }

    /**
     * Test javax.servlet package usage
     * BREAKS IN: Spring Boot 3.x (javax.servlet -> jakarta.servlet migration)
     */
    @Test
    public void testJavaxServletUsage() {
        try {
            // Test that javax.servlet classes are available
            Class.forName("javax.servlet.http.HttpServletRequest");
            Class.forName("javax.servlet.http.HttpServletResponse");
            Class.forName("javax.servlet.Filter");
            
            // In Spring Boot 2.x, these should be available
            // In Spring Boot 3.x, these will be replaced with jakarta.servlet
            System.out.println("javax.servlet classes are available (Spring Boot 2.x)");
            
        } catch (ClassNotFoundException e) {
            // Expected in Spring Boot 3.x
            System.out.println("EXPECTED FAILURE in Spring Boot 3.x: " + e.getMessage());
            assertTrue("Should be javax.servlet related", 
                      e.getMessage().contains("javax.servlet"));
        }
    }

    /**
     * Test deprecated Spring Boot properties
     * BREAKS IN: Spring Boot 3.x (many properties removed or renamed)
     */
    @Test
    public void testDeprecatedProperties() {
        try {
            // Test that deprecated properties are being used
            String initMode = applicationContext.getEnvironment()
                .getProperty("spring.datasource.initialization-mode");
            assertEquals("Should use deprecated initialization-mode", "always", initMode);
            
            String useNewIdGenerator = applicationContext.getEnvironment()
                .getProperty("spring.jpa.hibernate.use-new-id-generator-mappings");
            assertEquals("Should use deprecated use-new-id-generator-mappings", "false", useNewIdGenerator);
            
            String physicalStrategy = applicationContext.getEnvironment()
                .getProperty("spring.jpa.hibernate.naming.physical-strategy");
            assertNotNull("Should have deprecated physical-strategy", physicalStrategy);
            
            System.out.println("Deprecated properties are working (Spring Boot 2.x)");
            
        } catch (Exception e) {
            // May fail in Spring Boot 3.x due to property changes
            System.out.println("Property test exception: " + e.getMessage());
        }
    }

    /**
     * Test Spring Data Web configuration
     * BREAKS IN: Spring Boot 3.x (spring.data.web properties changed)
     */
    @Test
    public void testSpringDataWebConfig() {
        try {
            String pageSize = applicationContext.getEnvironment()
                .getProperty("spring.data.web.pageable.default-page-size");
            assertEquals("Should have deprecated pageable config", "10", pageSize);
            
            // In Spring Boot 2.x, this property should work
            // In Spring Boot 3.x, the property structure may change
            System.out.println("Spring Data Web config is working (Spring Boot 2.x)");
            
        } catch (Exception e) {
            System.out.println("Spring Data Web config exception: " + e.getMessage());
        }
    }

    /**
     * Test server.servlet.path configuration
     * BREAKS IN: Spring Boot 3.x (server.servlet.path deprecated)
     */
    @Test
    public void testServletPathConfig() {
        try {
            String servletPath = applicationContext.getEnvironment()
                .getProperty("server.servlet.path");
            assertEquals("Should have deprecated servlet path", "/api", servletPath);
            
            // This property is deprecated in Spring Boot 2.x and removed in 3.x
            System.out.println("server.servlet.path is working (Spring Boot 2.x)");
            
        } catch (Exception e) {
            System.out.println("Servlet path config exception: " + e.getMessage());
        }
    }

    /**
     * Test deprecated logging configuration
     * BREAKS IN: Spring Boot 3.x (logging.pattern.rolling-file-name changed)
     */
    @Test
    public void testDeprecatedLoggingConfig() {
        try {
            String rollingPattern = applicationContext.getEnvironment()
                .getProperty("logging.pattern.rolling-file-name");
            assertNotNull("Should have deprecated rolling file pattern", rollingPattern);
            assertTrue("Should contain date pattern", rollingPattern.contains("%d"));
            
            System.out.println("Deprecated logging config is working (Spring Boot 2.x)");
            
        } catch (Exception e) {
            System.out.println("Logging config exception: " + e.getMessage());
        }
    }

    /**
     * Test actuator endpoints configuration
     * BREAKS IN: Spring Boot 3.x (actuator endpoint configurations changed)
     */
    @Test
    public void testActuatorEndpoints() {
        try {
            // Test that actuator endpoints are accessible
            String healthResponse = restTemplate.getForObject(baseUrl + "/actuator/health", String.class);
            assertNotNull("Health endpoint should be accessible", healthResponse);
            assertTrue("Should contain status", healthResponse.contains("status"));
            
            // Test info endpoint
            String infoResponse = restTemplate.getForObject(baseUrl + "/actuator/info", String.class);
            assertNotNull("Info endpoint should be accessible", infoResponse);
            
            System.out.println("Actuator endpoints are working (Spring Boot 2.x)");
            
        } catch (Exception e) {
            // May fail in Spring Boot 3.x due to security or configuration changes
            System.out.println("Actuator endpoint exception: " + e.getMessage());
        }
    }

    /**
     * Test WebMvcConfigurerAdapter usage (if present)
     * BREAKS IN: Spring Boot 3.x (WebMvcConfigurerAdapter removed in Spring 5.0+)
     */
    @Test
    public void testWebMvcConfigurerAdapter() {
        try {
            // Check if WebMvcConfigurerAdapter is being used
            // This was already deprecated in Spring 5.0 but might still be in use
            Class.forName("org.springframework.web.servlet.config.annotation.WebMvcConfigurerAdapter");
            System.out.println("WebMvcConfigurerAdapter is available (legacy Spring)");
            
        } catch (ClassNotFoundException e) {
            // Expected in newer Spring versions
            System.out.println("WebMvcConfigurerAdapter not found (expected in Spring 5.0+): " + e.getMessage());
        }
    }

    /**
     * Integration test for multiple Spring Boot 2.x features
     * This test helps validate AutoMigrator's ability to detect
     * multiple Spring Boot migration issues
     */
    @Test
    public void testMultipleSpringBootIssues() {
        int issueCount = 0;
        
        // Check for javax.servlet usage
        try {
            Class.forName("javax.servlet.http.HttpServletRequest");
        } catch (ClassNotFoundException e) {
            issueCount++;
            System.out.println("Issue 1: javax.servlet not found");
        }
        
        // Check for WebSecurityConfigurerAdapter
        try {
            applicationContext.getBean("legacySecurityConfig");
        } catch (Exception e) {
            issueCount++;
            System.out.println("Issue 2: WebSecurityConfigurerAdapter config failed");
        }
        
        // Check deprecated properties
        String initMode = applicationContext.getEnvironment()
            .getProperty("spring.datasource.initialization-mode");
        if (initMode == null) {
            issueCount++;
            System.out.println("Issue 3: Deprecated initialization-mode property not working");
        }
        
        // Check servlet path
        String servletPath = applicationContext.getEnvironment()
            .getProperty("server.servlet.path");
        if (servletPath == null) {
            issueCount++;
            System.out.println("Issue 4: Deprecated server.servlet.path not working");
        }
        
        System.out.println("Total Spring Boot migration issues detected: " + issueCount + "/4");
        
        if (issueCount == 0) {
            System.out.println("EXPECTED: Running on Spring Boot 2.x with legacy support");
        } else {
            System.out.println("EXPECTED: Running on Spring Boot 3.x with breaking changes");
        }
    }
}