package com.example.automigrator;

import org.junit.Test;
import org.junit.Before;
import org.junit.After;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.test.context.TestPropertySource;

import static org.junit.Assert.*;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.ArrayList;
import java.util.regex.Pattern;
import java.util.regex.Matcher;

/**
 * Integration tests for AutoMigrator validation - These tests are specifically designed
 * to validate that the AutoMigrator tool can detect and fix migration issues in this
 * production Spring Boot project.
 * 
 * This test suite simulates the AutoMigrator's analysis and validation process:
 * 1. Scans source code for migration issues
 * 2. Validates detection of breaking changes
 * 3. Provides test cases for migration fixes
 * 4. Verifies post-migration functionality
 * 
 * AUTOMIGRATOR VALIDATION AREAS:
 * - Source code analysis and issue detection
 * - Maven POM analysis for dependency issues
 * - Configuration file analysis for deprecated properties
 * - Test execution to validate fixes
 * - Migration report generation
 */
@RunWith(SpringRunner.class)
@SpringBootTest
@TestPropertySource(properties = {
    "automigrator.test.mode=true",
    "automigrator.source.path=src/main/java",
    "automigrator.test.path=src/test/java",
    "automigrator.config.path=src/main/resources"
})
public class AutoMigratorIntegrationTest {

    private static final String PROJECT_ROOT = System.getProperty("user.dir");
    private static final String SOURCE_PATH = PROJECT_ROOT + "/src/main/java";
    private static final String TEST_PATH = PROJECT_ROOT + "/src/test/java";
    private static final String RESOURCES_PATH = PROJECT_ROOT + "/src/main/resources";
    private static final String POM_PATH = PROJECT_ROOT + "/pom.xml";

    private List<String> detectedIssues;
    private List<String> migrationRecommendations;

    @Before
    public void setUp() {
        detectedIssues = new ArrayList<>();
        migrationRecommendations = new ArrayList<>();
        System.out.println("AutoMigrator Integration Test - Project Root: " + PROJECT_ROOT);
    }

    @After
    public void tearDown() {
        System.out.println("\n=== AUTOMIGRATOR VALIDATION SUMMARY ===");
        System.out.println("Issues Detected: " + detectedIssues.size());
        System.out.println("Recommendations Generated: " + migrationRecommendations.size());
        System.out.println("========================================\n");
    }

    /**
     * Test AutoMigrator's ability to detect Java 8 specific issues
     * This validates the source code analysis capabilities
     */
    @Test
    public void testJava8IssueDetection() {
        System.out.println("Testing AutoMigrator Java 8 issue detection...");
        
        try {
            // Scan LegacyJavaUtils.java for Java 8 specific issues
            Path legacyUtilsPath = Paths.get(SOURCE_PATH + "/com/example/util/LegacyJavaUtils.java");
            if (Files.exists(legacyUtilsPath)) {
                List<String> lines = Files.readAllLines(legacyUtilsPath);
                String content = String.join("\n", lines);
                
                // Test 1: Detect deprecated Date constructor
                if (content.contains("new Date(")) {
                    detectedIssues.add("JAVA8_ISSUE: Deprecated Date constructor usage detected");
                    migrationRecommendations.add("Replace Date constructors with LocalDateTime or Instant");
                }
                
                // Test 2: Detect JAXB DatatypeConverter
                if (content.contains("DatatypeConverter")) {
                    detectedIssues.add("JAVA8_ISSUE: JAXB DatatypeConverter usage detected");
                    migrationRecommendations.add("Replace DatatypeConverter with Base64 encoder/decoder");
                }
                
                // Test 3: Detect Observable/Observer pattern
                if (content.contains("Observable") || content.contains("Observer")) {
                    detectedIssues.add("JAVA8_ISSUE: Deprecated Observable/Observer pattern detected");
                    migrationRecommendations.add("Replace Observer pattern with modern alternatives (EventBus, Reactive Streams)");
                }
                
                // Test 4: Detect internal JDK class access
                if (content.contains("sun.") || content.contains("com.sun.")) {
                    detectedIssues.add("JAVA8_ISSUE: Internal JDK class access detected");
                    migrationRecommendations.add("Replace internal JDK class usage with public APIs");
                }
                
                // Test 5: Detect Applet usage
                if (content.contains("java.applet")) {
                    detectedIssues.add("JAVA8_ISSUE: Applet API usage detected");
                    migrationRecommendations.add("Remove Applet dependencies (removed in Java 11+)");
                }
                
                // Test 6: Detect deprecated Thread methods
                if (content.contains("Thread.stop()") || content.contains("runFinalizersOnExit")) {
                    detectedIssues.add("JAVA8_ISSUE: Deprecated Thread methods detected");
                    migrationRecommendations.add("Replace deprecated Thread methods with safe alternatives");
                }
                
                System.out.println("Java 8 issues detected: " + 
                                 detectedIssues.stream().filter(issue -> issue.contains("JAVA8_ISSUE")).count());
            } else {
                fail("LegacyJavaUtils.java not found - required for AutoMigrator testing");
            }
        } catch (IOException e) {
            fail("Failed to read source files: " + e.getMessage());
        }
    }

    /**
     * Test AutoMigrator's ability to detect security issues
     * This validates the security analysis capabilities
     */
    @Test
    public void testSecurityIssueDetection() {
        System.out.println("Testing AutoMigrator security issue detection...");
        
        try {
            // Scan LegacySecurityService.java for security issues
            Path securityServicePath = Paths.get(SOURCE_PATH + "/com/example/service/LegacySecurityService.java");
            if (Files.exists(securityServicePath)) {
                List<String> lines = Files.readAllLines(securityServicePath);
                String content = String.join("\n", lines);
                
                // Test 1: Detect weak algorithms
                String[] weakAlgorithms = {"DES", "MD5", "SHA1PRNG", "RC4"};
                for (String algorithm : weakAlgorithms) {
                    if (content.contains(algorithm)) {
                        detectedIssues.add("SECURITY_ISSUE: Weak cryptographic algorithm detected: " + algorithm);
                        migrationRecommendations.add("Replace " + algorithm + " with stronger alternatives (AES, SHA-256, etc.)");
                    }
                }
                
                // Test 2: Detect weak SSL/TLS protocols
                String[] weakProtocols = {"SSLv3", "TLSv1", "TLSv1.1"};
                for (String protocol : weakProtocols) {
                    if (content.contains(protocol)) {
                        detectedIssues.add("SECURITY_ISSUE: Weak SSL/TLS protocol detected: " + protocol);
                        migrationRecommendations.add("Replace " + protocol + " with TLSv1.2 or TLSv1.3");
                    }
                }
                
                // Test 3: Detect weak key sizes
                if (content.contains("512")) {
                    detectedIssues.add("SECURITY_ISSUE: Weak key size detected (512-bit)");
                    migrationRecommendations.add("Use minimum 2048-bit keys for RSA");
                }
                
                // Test 4: Detect insecure certificate validation
                if (content.contains("TrustManager") && content.contains("checkClientTrusted")) {
                    detectedIssues.add("SECURITY_ISSUE: Custom TrustManager implementation detected");
                    migrationRecommendations.add("Review TrustManager implementation for security vulnerabilities");
                }
                
                System.out.println("Security issues detected: " + 
                                 detectedIssues.stream().filter(issue -> issue.contains("SECURITY_ISSUE")).count());
            } else {
                fail("LegacySecurityService.java not found - required for AutoMigrator testing");
            }
        } catch (IOException e) {
            fail("Failed to read security service file: " + e.getMessage());
        }
    }

    /**
     * Test AutoMigrator's ability to detect Spring Boot issues
     * This validates the Spring Boot configuration analysis capabilities
     */
    @Test
    public void testSpringBootIssueDetection() {
        System.out.println("Testing AutoMigrator Spring Boot issue detection...");
        
        try {
            // Scan LegacySpringConfig.java for Spring Boot issues
            Path springConfigPath = Paths.get(SOURCE_PATH + "/com/example/config/LegacySpringConfig.java");
            if (Files.exists(springConfigPath)) {
                List<String> lines = Files.readAllLines(springConfigPath);
                String content = String.join("\n", lines);
                
                // Test 1: Detect WebSecurityConfigurerAdapter
                if (content.contains("WebSecurityConfigurerAdapter")) {
                    detectedIssues.add("SPRING_ISSUE: WebSecurityConfigurerAdapter usage detected");
                    migrationRecommendations.add("Replace WebSecurityConfigurerAdapter with SecurityFilterChain");
                }
                
                // Test 2: Detect javax.servlet imports
                if (content.contains("javax.servlet")) {
                    detectedIssues.add("SPRING_ISSUE: javax.servlet package usage detected");
                    migrationRecommendations.add("Replace javax.servlet with jakarta.servlet");
                }
                
                // Test 3: Detect WebMvcConfigurerAdapter
                if (content.contains("WebMvcConfigurerAdapter")) {
                    detectedIssues.add("SPRING_ISSUE: WebMvcConfigurerAdapter usage detected");
                    migrationRecommendations.add("Replace WebMvcConfigurerAdapter with WebMvcConfigurer");
                }
                
                // Test 4: Detect SecurityProperties.User
                if (content.contains("SecurityProperties.User")) {
                    detectedIssues.add("SPRING_ISSUE: SecurityProperties.User usage detected");
                    migrationRecommendations.add("Replace SecurityProperties.User with custom user configuration");
                }
                
                System.out.println("Spring Boot issues detected: " + 
                                 detectedIssues.stream().filter(issue -> issue.contains("SPRING_ISSUE")).count());
            } else {
                fail("LegacySpringConfig.java not found - required for AutoMigrator testing");
            }
        } catch (IOException e) {
            fail("Failed to read Spring config file: " + e.getMessage());
        }
    }

    /**
     * Test AutoMigrator's ability to detect Maven POM issues
     * This validates the dependency analysis capabilities
     */
    @Test
    public void testMavenPomIssueDetection() {
        System.out.println("Testing AutoMigrator Maven POM issue detection...");
        
        try {
            // Scan pom.xml for dependency issues
            Path pomPath = Paths.get(POM_PATH);
            if (Files.exists(pomPath)) {
                List<String> lines = Files.readAllLines(pomPath);
                String content = String.join("\n", lines);
                
                // Test 1: Detect Java 8 version
                if (content.contains("<java.version>8</java.version>") || 
                    content.contains("<maven.compiler.source>8</maven.compiler.source>")) {
                    detectedIssues.add("MAVEN_ISSUE: Java 8 version detected in POM");
                    migrationRecommendations.add("Update Java version to 11, 17, or 21");
                }
                
                // Test 2: Detect old Spring Boot version
                Pattern springBootPattern = Pattern.compile("<spring-boot.version>2\\.[0-9]+\\.[0-9]+</spring-boot.version>");
                Matcher springBootMatcher = springBootPattern.matcher(content);
                if (springBootMatcher.find()) {
                    detectedIssues.add("MAVEN_ISSUE: Spring Boot 2.x version detected");
                    migrationRecommendations.add("Update Spring Boot to 3.x version");
                }
                
                // Test 3: Detect javax dependencies
                if (content.contains("javax.servlet-api") || content.contains("javax.xml.bind")) {
                    detectedIssues.add("MAVEN_ISSUE: javax dependencies detected");
                    migrationRecommendations.add("Replace javax dependencies with jakarta equivalents");
                }
                
                // Test 4: Detect old JUnit version
                if (content.contains("<junit.version>4.")) {
                    detectedIssues.add("MAVEN_ISSUE: JUnit 4 version detected");
                    migrationRecommendations.add("Upgrade to JUnit 5");
                }
                
                // Test 5: Detect deprecated Maven plugins
                if (content.contains("<maven-compiler-plugin>") && content.contains("<version>3.8")) {
                    detectedIssues.add("MAVEN_ISSUE: Old Maven compiler plugin version detected");
                    migrationRecommendations.add("Update Maven compiler plugin to latest version");
                }
                
                // Test 6: Detect HTTP repositories
                if (content.contains("http://") && content.contains("<repository>")) {
                    detectedIssues.add("MAVEN_ISSUE: HTTP repository detected (security risk)");
                    migrationRecommendations.add("Replace HTTP repositories with HTTPS");
                }
                
                System.out.println("Maven POM issues detected: " + 
                                 detectedIssues.stream().filter(issue -> issue.contains("MAVEN_ISSUE")).count());
            } else {
                fail("pom.xml not found - required for AutoMigrator testing");
            }
        } catch (IOException e) {
            fail("Failed to read pom.xml: " + e.getMessage());
        }
    }

    /**
     * Test AutoMigrator's ability to detect configuration issues
     * This validates the configuration file analysis capabilities
     */
    @Test
    public void testConfigurationIssueDetection() {
        System.out.println("Testing AutoMigrator configuration issue detection...");
        
        try {
            // Scan application.yml for configuration issues
            Path configPath = Paths.get(RESOURCES_PATH + "/application.yml");
            if (Files.exists(configPath)) {
                List<String> lines = Files.readAllLines(configPath);
                String content = String.join("\n", lines);
                
                // Test 1: Detect deprecated Spring Boot properties
                String[] deprecatedProps = {
                    "initialization-mode",
                    "use-new-id-generator-mappings",
                    "physical-strategy",
                    "spring.data.web",
                    "server.servlet.path",
                    "rolling-file-name"
                };
                
                for (String prop : deprecatedProps) {
                    if (content.contains(prop)) {
                        detectedIssues.add("CONFIG_ISSUE: Deprecated property detected: " + prop);
                        migrationRecommendations.add("Update or remove deprecated property: " + prop);
                    }
                }
                
                // Test 2: Detect old actuator configuration
                if (content.contains("management.endpoints.web.exposure.include")) {
                    String[] lines_array = content.split("\n");
                    for (String line : lines_array) {
                        if (line.contains("management.endpoints.web.exposure.include") && 
                            (line.contains("*") || line.contains("env") || line.contains("configprops"))) {
                            detectedIssues.add("CONFIG_ISSUE: Potentially insecure actuator endpoint exposure");
                            migrationRecommendations.add("Review actuator endpoint security configuration");
                            break;
                        }
                    }
                }
                
                System.out.println("Configuration issues detected: " + 
                                 detectedIssues.stream().filter(issue -> issue.contains("CONFIG_ISSUE")).count());
            } else {
                System.out.println("application.yml not found - skipping configuration analysis");
            }
        } catch (IOException e) {
            System.out.println("Failed to read configuration file: " + e.getMessage());
        }
    }

    /**
     * Test AutoMigrator's test execution capabilities
     * This validates that the AutoMigrator can run tests to verify fixes
     */
    @Test
    public void testAutoMigratorTestExecution() {
        System.out.println("Testing AutoMigrator test execution capabilities...");
        
        // Verify that migration validation tests exist
        String[] requiredTestFiles = {
            "/com/example/util/LegacyJavaUtilsTest.java",
            "/com/example/service/LegacySecurityServiceTest.java",
            "/com/example/config/LegacySpringConfigTest.java",
            "/com/example/integration/MigrationValidationTest.java"
        };
        
        for (String testFile : requiredTestFiles) {
            Path testPath = Paths.get(TEST_PATH + testFile);
            if (Files.exists(testPath)) {
                System.out.println("✅ Found test file: " + testFile);
            } else {
                detectedIssues.add("TEST_ISSUE: Missing test file: " + testFile);
                migrationRecommendations.add("Create comprehensive test for: " + testFile);
            }
        }
        
        // Verify test coverage for breaking changes
        try {
            Path migrationTestPath = Paths.get(TEST_PATH + "/com/example/integration/MigrationValidationTest.java");
            if (Files.exists(migrationTestPath)) {
                List<String> lines = Files.readAllLines(migrationTestPath);
                String content = String.join("\n", lines);
                
                // Check for comprehensive test methods
                String[] requiredTestMethods = {
                    "testJavaVersionCompatibility",
                    "testSecurityCompatibility", 
                    "testSpringBootCompatibility",
                    "testDependencyCompatibility",
                    "generateMigrationReport"
                };
                
                for (String method : requiredTestMethods) {
                    if (content.contains(method)) {
                        System.out.println("✅ Found test method: " + method);
                    } else {
                        detectedIssues.add("TEST_ISSUE: Missing test method: " + method);
                        migrationRecommendations.add("Implement test method: " + method);
                    }
                }
            }
        } catch (IOException e) {
            detectedIssues.add("TEST_ISSUE: Failed to analyze test files: " + e.getMessage());
        }
        
        System.out.println("Test execution validation completed.");
    }

    /**
     * Generate AutoMigrator validation report
     * This creates a comprehensive report for the AutoMigrator tool
     */
    @Test
    public void generateAutoMigratorValidationReport() {
        System.out.println("Generating AutoMigrator validation report...");
        
        // Run all detection tests
        testJava8IssueDetection();
        testSecurityIssueDetection();
        testSpringBootIssueDetection();
        testMavenPomIssueDetection();
        testConfigurationIssueDetection();
        testAutoMigratorTestExecution();
        
        // Categorize issues for AutoMigrator
        long java8Issues = detectedIssues.stream().filter(issue -> issue.contains("JAVA8_ISSUE")).count();
        long securityIssues = detectedIssues.stream().filter(issue -> issue.contains("SECURITY_ISSUE")).count();
        long springIssues = detectedIssues.stream().filter(issue -> issue.contains("SPRING_ISSUE")).count();
        long mavenIssues = detectedIssues.stream().filter(issue -> issue.contains("MAVEN_ISSUE")).count();
        long configIssues = detectedIssues.stream().filter(issue -> issue.contains("CONFIG_ISSUE")).count();
        long testIssues = detectedIssues.stream().filter(issue -> issue.contains("TEST_ISSUE")).count();
        
        // Generate AutoMigrator report
        System.out.println("\n=== AUTOMIGRATOR VALIDATION REPORT ===");
        System.out.println("Project: production-spring-project");
        System.out.println("Analysis Date: " + java.time.LocalDateTime.now());
        System.out.println("Total Issues Detected: " + detectedIssues.size());
        System.out.println("Total Recommendations: " + migrationRecommendations.size());
        System.out.println();
        System.out.println("Issue Breakdown:");
        System.out.println("  Java 8 Compatibility Issues: " + java8Issues);
        System.out.println("  Security Issues: " + securityIssues);
        System.out.println("  Spring Boot Issues: " + springIssues);
        System.out.println("  Maven/Dependency Issues: " + mavenIssues);
        System.out.println("  Configuration Issues: " + configIssues);
        System.out.println("  Test Coverage Issues: " + testIssues);
        System.out.println();
        
        // AutoMigrator readiness assessment
        if (detectedIssues.size() == 0) {
            System.out.println("🎉 AUTOMIGRATOR VALIDATION: PASSED");
            System.out.println("   No migration issues detected. Project is ready for migration.");
        } else if (detectedIssues.size() < 10) {
            System.out.println("✅ AUTOMIGRATOR VALIDATION: GOOD");
            System.out.println("   Minor issues detected. AutoMigrator should handle these easily.");
        } else if (detectedIssues.size() < 20) {
            System.out.println("⚠️  AUTOMIGRATOR VALIDATION: MODERATE");
            System.out.println("   Moderate issues detected. AutoMigrator will need to apply multiple fixes.");
        } else {
            System.out.println("❌ AUTOMIGRATOR VALIDATION: COMPLEX");
            System.out.println("   Complex migration required. AutoMigrator will need comprehensive analysis.");
        }
        
        System.out.println("\n=== AUTOMIGRATOR RECOMMENDATIONS ===");
        System.out.println("Priority Order for AutoMigrator:");
        System.out.println("1. Fix Maven/Dependency issues first");
        System.out.println("2. Address Java 8 compatibility issues");
        System.out.println("3. Update Spring Boot configurations");
        System.out.println("4. Resolve security vulnerabilities");
        System.out.println("5. Update configuration properties");
        System.out.println("6. Enhance test coverage");
        System.out.println("=====================================\n");
        
        // Validate that we have sufficient test cases for AutoMigrator
        assertTrue("AutoMigrator should detect at least some migration issues", detectedIssues.size() > 0);
        assertTrue("AutoMigrator should provide recommendations", migrationRecommendations.size() > 0);
        
        System.out.println("AutoMigrator validation report generated successfully.");
    }
}