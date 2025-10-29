package com.example.integration;

import org.junit.Test;
import org.junit.Before;
import org.junit.After;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.web.server.LocalServerPort;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;

import com.example.util.LegacyJavaUtils;
import com.example.service.LegacySecurityService;
import com.example.config.LegacySpringConfig;

import static org.junit.Assert.*;
import static org.hamcrest.CoreMatchers.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

/**
 * Integration tests for migration validation - These tests validate the entire application's
 * readiness for migration to higher Java versions (11, 17, 21) and Spring Boot 3.x.
 * 
 * This test suite is designed to be used by the AutoMigrator to:
 * 1. Identify all breaking changes before migration
 * 2. Validate that fixes have been applied correctly
 * 3. Ensure the application works after migration
 * 
 * MIGRATION ISSUES TESTED:
 * - Java 8 -> Java 11/17/21 compatibility
 * - Spring Boot 2.x -> Spring Boot 3.x compatibility
 * - Security algorithm and protocol compatibility
 * - Dependency version compatibility
 * - Configuration property compatibility
 */
@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class MigrationValidationTest {

    @Autowired
    private ApplicationContext applicationContext;

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    private LegacyJavaUtils legacyJavaUtils;
    private LegacySecurityService legacySecurityService;
    private List<String> migrationIssues;

    @Before
    public void setUp() {
        legacyJavaUtils = new LegacyJavaUtils();
        legacySecurityService = new LegacySecurityService();
        migrationIssues = new ArrayList<>();
    }

    @After
    public void tearDown() {
        // Print summary of migration issues found
        System.out.println("\n=== MIGRATION VALIDATION SUMMARY ===");
        System.out.println("Total issues found: " + migrationIssues.size());
        for (int i = 0; i < migrationIssues.size(); i++) {
            System.out.println((i + 1) + ". " + migrationIssues.get(i));
        }
        System.out.println("=====================================\n");
    }

    /**
     * Comprehensive Java version compatibility test
     * Tests all Java 8 specific code that will break in higher versions
     */
    @Test
    public void testJavaVersionCompatibility() {
        System.out.println("Testing Java version compatibility...");
        
        // Test 1: Deprecated Date constructors
        try {
            legacyJavaUtils.createLegacyDate(2023, 1, 1);
        } catch (Exception e) {
            migrationIssues.add("Java Date API: Deprecated Date constructors - " + e.getMessage());
        }
        
        // Test 2: JAXB DatatypeConverter
        try {
            legacyJavaUtils.encodeBase64("test".getBytes());
        } catch (NoClassDefFoundError e) {
            migrationIssues.add("JAXB API: javax.xml.bind.DatatypeConverter not available - " + e.getMessage());
        } catch (Exception e) {
            migrationIssues.add("JAXB API: Unexpected error - " + e.getMessage());
        }
        
        // Test 3: Observable/Observer pattern
        try {
            LegacyJavaUtils.LegacyObservableService observableService = new LegacyJavaUtils.LegacyObservableService();
            observableService.addObserver((o, arg) -> System.out.println("Observer notified"));
            observableService.notifyClients("test");
        } catch (Exception e) {
            migrationIssues.add("Observer Pattern: Deprecated Observable/Observer - " + e.getMessage());
        }
        
        // Test 4: Internal JDK class access
        try {
            legacyJavaUtils.accessInternalJdkClass();
        } catch (Exception e) {
            migrationIssues.add("JDK Internals: Access to internal classes restricted - " + e.getMessage());
        }
        
        // Test 5: Applet usage
        try {
            // Check if applet classes are available
            assertNotNull("LegacyAppletComponent should exist", LegacyJavaUtils.LegacyAppletComponent.class);
        } catch (NoClassDefFoundError e) {
            migrationIssues.add("Applet API: java.applet package removed - " + e.getMessage());
        } catch (Exception e) {
            migrationIssues.add("Applet API: Unexpected error - " + e.getMessage());
        }
        
        // Test 6: Security ACL usage
        try {
            // Check if security ACL classes are available
            Class.forName("java.security.acl.Acl");
        } catch (ClassNotFoundException e) {
            migrationIssues.add("Security ACL: java.security.acl package removed - " + e.getMessage());
        } catch (Exception e) {
            migrationIssues.add("Security ACL: Unexpected error - " + e.getMessage());
        }
        
        // Test 7: Web Service usage
        try {
            // Check if web service classes are available
            Class.forName("javax.xml.ws.WebServiceContext");
        } catch (ClassNotFoundException e) {
            migrationIssues.add("Web Services: javax.xml.ws package removed - " + e.getMessage());
        } catch (Exception e) {
            migrationIssues.add("Web Services: Unexpected error - " + e.getMessage());
        }
        
        System.out.println("Java compatibility test completed. Issues found: " + 
                          migrationIssues.stream().filter(issue -> issue.contains("Java") || 
                                                                   issue.contains("JAXB") || 
                                                                   issue.contains("Observer") ||
                                                                   issue.contains("JDK") ||
                                                                   issue.contains("Applet") ||
                                                                   issue.contains("Security ACL") ||
                                                                   issue.contains("Web Services")).count());
    }

    /**
     * Comprehensive security compatibility test
     * Tests all security-related code that will break in higher Java versions
     */
    @Test
    public void testSecurityCompatibility() {
        System.out.println("Testing security compatibility...");
        
        // Test 1: Weak random generation
        try {
            legacySecurityService.createLegacySecureRandom();
        } catch (Exception e) {
            migrationIssues.add("Security: Weak random generation (SHA1PRNG) - " + e.getMessage());
        }
        
        // Test 2: DES encryption
        try {
            legacySecurityService.createLegacyDESCipher();
        } catch (Exception e) {
            migrationIssues.add("Security: DES encryption disabled - " + e.getMessage());
        }
        
        // Test 3: MD5 hashing
        try {
            legacySecurityService.createLegacyMD5Digest();
        } catch (Exception e) {
            migrationIssues.add("Security: MD5 hashing deprecated - " + e.getMessage());
        }
        
        // Test 4: Weak SSL context
        try {
            legacySecurityService.createLegacySSLContext();
        } catch (Exception e) {
            migrationIssues.add("Security: Weak SSL/TLS protocols disabled - " + e.getMessage());
        }
        
        // Test 5: RC4 cipher
        try {
            legacySecurityService.createLegacyRC4Cipher();
        } catch (Exception e) {
            migrationIssues.add("Security: RC4 cipher disabled - " + e.getMessage());
        }
        
        // Test 6: Weak key generation
        try {
            legacySecurityService.createWeakKeyGenerator();
        } catch (Exception e) {
            migrationIssues.add("Security: Weak key generation rejected - " + e.getMessage());
        }
        
        // Test 7: Certificate validation disabling
        try {
            legacySecurityService.disableCertificateValidation();
        } catch (Exception e) {
            migrationIssues.add("Security: Certificate validation disabling blocked - " + e.getMessage());
        }
        
        System.out.println("Security compatibility test completed. Issues found: " + 
                          migrationIssues.stream().filter(issue -> issue.contains("Security")).count());
    }

    /**
     * Comprehensive Spring Boot compatibility test
     * Tests all Spring Boot 2.x specific code that will break in Spring Boot 3.x
     */
    @Test
    public void testSpringBootCompatibility() {
        System.out.println("Testing Spring Boot compatibility...");
        
        // Test 1: WebSecurityConfigurerAdapter
        try {
            applicationContext.getBean("legacySecurityConfig");
        } catch (Exception e) {
            migrationIssues.add("Spring Security: WebSecurityConfigurerAdapter removed - " + e.getMessage());
        }
        
        // Test 2: javax.servlet package
        try {
            Class.forName("javax.servlet.http.HttpServletRequest");
        } catch (ClassNotFoundException e) {
            migrationIssues.add("Servlet API: javax.servlet -> jakarta.servlet migration required - " + e.getMessage());
        }
        
        // Test 3: Deprecated properties
        Properties env = System.getProperties();
        String[] deprecatedProps = {
            "spring.datasource.initialization-mode",
            "spring.jpa.hibernate.use-new-id-generator-mappings",
            "spring.jpa.hibernate.naming.physical-strategy",
            "spring.data.web.pageable.default-page-size",
            "server.servlet.path",
            "logging.pattern.rolling-file-name"
        };
        
        for (String prop : deprecatedProps) {
            String value = applicationContext.getEnvironment().getProperty(prop);
            if (value != null) {
                migrationIssues.add("Spring Boot Properties: Deprecated property '" + prop + "' in use");
            }
        }
        
        // Test 4: WebMvcConfigurerAdapter
        try {
            Class.forName("org.springframework.web.servlet.config.annotation.WebMvcConfigurerAdapter");
        } catch (ClassNotFoundException e) {
            migrationIssues.add("Spring MVC: WebMvcConfigurerAdapter removed - " + e.getMessage());
        }
        
        System.out.println("Spring Boot compatibility test completed. Issues found: " + 
                          migrationIssues.stream().filter(issue -> issue.contains("Spring")).count());
    }

    /**
     * Test Maven dependency compatibility
     * Validates that current dependencies are compatible with target versions
     */
    @Test
    public void testDependencyCompatibility() {
        System.out.println("Testing dependency compatibility...");
        
        // Test JUnit 4 vs JUnit 5
        try {
            Class.forName("org.junit.Test");
            migrationIssues.add("Dependencies: Using JUnit 4 - consider upgrading to JUnit 5");
        } catch (ClassNotFoundException e) {
            // JUnit 5 is being used, which is good
        }
        
        // Test javax vs jakarta packages
        try {
            Class.forName("javax.servlet.http.HttpServletRequest");
            migrationIssues.add("Dependencies: javax.servlet-api should be replaced with jakarta.servlet-api");
        } catch (ClassNotFoundException e) {
            // jakarta is being used, which is good for Spring Boot 3.x
        }
        
        try {
            Class.forName("javax.xml.bind.DatatypeConverter");
            migrationIssues.add("Dependencies: javax.xml.bind should be replaced with jakarta.xml.bind");
        } catch (ClassNotFoundException e) {
            // jakarta or no JAXB dependency
        }
        
        // Test Hibernate version compatibility
        try {
            Class<?> hibernateClass = Class.forName("org.hibernate.Session");
            Package hibernatePackage = hibernateClass.getPackage();
            String version = hibernatePackage.getImplementationVersion();
            if (version != null && version.startsWith("5.")) {
                migrationIssues.add("Dependencies: Hibernate 5.x may have compatibility issues with newer Spring Boot");
            }
        } catch (ClassNotFoundException e) {
            // Hibernate not found
        }
        
        System.out.println("Dependency compatibility test completed. Issues found: " + 
                          migrationIssues.stream().filter(issue -> issue.contains("Dependencies")).count());
    }

    /**
     * Test application startup and basic functionality
     * Ensures the application can start and serve requests
     */
    @Test
    public void testApplicationFunctionality() {
        System.out.println("Testing application functionality...");
        
        // Test 1: Application context loads
        assertNotNull("Application context should load", applicationContext);
        // Note: isActive() method is not available in Spring Boot 2.x ApplicationContext
        // Using a different check for context validity
        assertTrue("Application context should have beans", applicationContext.getBeanDefinitionCount() > 0);
        
        // Test 2: Basic HTTP endpoint
        try {
            ResponseEntity<String> response = restTemplate.getForEntity("http://localhost:" + port + "/actuator/health", String.class);
            if (response.getStatusCode() != HttpStatus.OK) {
                migrationIssues.add("Application: Health endpoint not accessible - " + response.getStatusCode());
            }
        } catch (Exception e) {
            migrationIssues.add("Application: Health endpoint error - " + e.getMessage());
        }
        
        // Test 3: Configuration beans
        try {
            LegacySpringConfig config = applicationContext.getBean(LegacySpringConfig.class);
            assertNotNull("LegacySpringConfig should be available", config);
        } catch (Exception e) {
            migrationIssues.add("Application: Configuration bean loading failed - " + e.getMessage());
        }
        
        System.out.println("Application functionality test completed.");
    }

    /**
     * Generate migration report
     * Creates a comprehensive report of all issues found
     */
    @Test
    public void generateMigrationReport() {
        System.out.println("Generating migration report...");
        
        // Run all compatibility tests
        testJavaVersionCompatibility();
        testSecurityCompatibility();
        testSpringBootCompatibility();
        testDependencyCompatibility();
        testApplicationFunctionality();
        
        // Categorize issues
        long javaIssues = migrationIssues.stream().filter(issue -> 
            issue.contains("Java") || issue.contains("JAXB") || issue.contains("Observer") ||
            issue.contains("JDK") || issue.contains("Applet") || issue.contains("Security ACL") ||
            issue.contains("Web Services")).count();
            
        long securityIssues = migrationIssues.stream().filter(issue -> 
            issue.contains("Security")).count();
            
        long springIssues = migrationIssues.stream().filter(issue -> 
            issue.contains("Spring")).count();
            
        long dependencyIssues = migrationIssues.stream().filter(issue -> 
            issue.contains("Dependencies")).count();
            
        long applicationIssues = migrationIssues.stream().filter(issue -> 
            issue.contains("Application")).count();
        
        // Generate report
        System.out.println("\n=== COMPREHENSIVE MIGRATION REPORT ===");
        System.out.println("Java Version Issues: " + javaIssues);
        System.out.println("Security Issues: " + securityIssues);
        System.out.println("Spring Boot Issues: " + springIssues);
        System.out.println("Dependency Issues: " + dependencyIssues);
        System.out.println("Application Issues: " + applicationIssues);
        System.out.println("Total Issues: " + migrationIssues.size());
        System.out.println("=======================================");
        
        // Determine migration readiness
        if (migrationIssues.size() == 0) {
            System.out.println("✅ APPLICATION IS READY FOR MIGRATION");
        } else if (migrationIssues.size() < 5) {
            System.out.println("⚠️  APPLICATION HAS MINOR MIGRATION ISSUES");
        } else if (migrationIssues.size() < 15) {
            System.out.println("🔶 APPLICATION HAS MODERATE MIGRATION ISSUES");
        } else {
            System.out.println("❌ APPLICATION HAS MAJOR MIGRATION ISSUES");
        }
        
        // Provide recommendations
        System.out.println("\n=== MIGRATION RECOMMENDATIONS ===");
        if (javaIssues > 0) {
            System.out.println("• Update Java 8 specific code (Date API, JAXB, Observer pattern)");
        }
        if (securityIssues > 0) {
            System.out.println("• Replace weak cryptographic algorithms and protocols");
        }
        if (springIssues > 0) {
            System.out.println("• Migrate Spring Boot 2.x configurations to 3.x");
        }
        if (dependencyIssues > 0) {
            System.out.println("• Update dependencies to compatible versions");
        }
        if (applicationIssues > 0) {
            System.out.println("• Fix application startup and configuration issues");
        }
        System.out.println("==================================\n");
    }
}