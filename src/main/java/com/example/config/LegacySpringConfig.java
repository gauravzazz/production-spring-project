package com.example.config;

import org.springframework.boot.autoconfigure.security.SecurityProperties;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurerAdapter;

import javax.servlet.Filter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * This configuration class contains Spring Boot 2.x specific code that will break
 * when migrating to Spring Boot 3.x due to deprecated classes and changed APIs.
 */
@Configuration
public class LegacySpringConfig {

    /**
     * BREAKING CHANGE: WebSecurityConfigurerAdapter was deprecated in Spring Security 5.7
     * and removed in Spring Boot 3.x. Should be replaced with SecurityFilterChain bean.
     */
    @Configuration
    public static class LegacySecurityConfig extends WebSecurityConfigurerAdapter {
        
        @Override
        protected void configure(HttpSecurity http) throws Exception {
            // This method and class are deprecated and removed in Spring Boot 3.x
            http.authorizeRequests()
                .antMatchers("/api/public/**").permitAll()
                .anyRequest().authenticated()
                .and()
                .oauth2Login();
        }
    }

    /**
     * BREAKING CHANGE: WebMvcConfigurerAdapter was deprecated in Spring 5.0
     * and removed in Spring Boot 3.x. Should implement WebMvcConfigurer directly.
     */
    @Configuration
    public static class LegacyWebMvcConfig extends WebMvcConfigurerAdapter {
        
        @Override
        public void addCorsMappings(org.springframework.web.servlet.config.annotation.CorsRegistry registry) {
            // This class is deprecated and removed in Spring Boot 3.x
            registry.addMapping("/api/**")
                .allowedOrigins("*")
                .allowedMethods("GET", "POST", "PUT", "DELETE");
        }
    }

    /**
     * BREAKING CHANGE: javax.servlet package was replaced with jakarta.servlet in Spring Boot 3.x
     * This will cause compilation errors as javax.servlet classes are not available.
     */
    @Bean
    public FilterRegistrationBean<Filter> legacyServletFilter() {
        FilterRegistrationBean<Filter> registration = new FilterRegistrationBean<>();
        
        // javax.servlet.Filter will not be available in Spring Boot 3.x (Jakarta EE migration)
        registration.setFilter(new Filter() {
            @Override
            public void doFilter(javax.servlet.ServletRequest request, 
                               javax.servlet.ServletResponse response, 
                               javax.servlet.FilterChain chain) 
                    throws java.io.IOException, javax.servlet.ServletException {
                
                HttpServletRequest httpRequest = (HttpServletRequest) request;
                HttpServletResponse httpResponse = (HttpServletResponse) response;
                
                // This code will break in Spring Boot 3.x due to Jakarta EE migration
                httpResponse.setHeader("X-Legacy-Filter", "true");
                chain.doFilter(request, response);
            }
        });
        
        registration.addUrlPatterns("/api/*");
        return registration;
    }

    /**
     * BREAKING CHANGE: SecurityProperties.User was removed in Spring Boot 3.x
     * Should be replaced with custom user configuration or Spring Security's user details.
     */
    @Bean
    @ConfigurationProperties(prefix = "spring.security.user")
    public SecurityProperties.User legacySecurityUser() {
        // SecurityProperties.User class was removed in Spring Boot 3.x
        return new SecurityProperties.User();
    }

    /**
     * BREAKING CHANGE: Using deprecated Spring Boot properties
     * These properties were renamed or removed in Spring Boot 3.x.
     */
    public void configureLegacyProperties() {
        // These properties were changed or removed in Spring Boot 3.x:
        
        // spring.jpa.hibernate.use-new-id-generator-mappings was removed
        System.setProperty("spring.jpa.hibernate.use-new-id-generator-mappings", "true");
        
        // server.servlet.path was renamed to spring.mvc.servlet.path
        System.setProperty("server.servlet.path", "/api");
        
        // spring.datasource.initialization-mode was replaced with spring.sql.init.mode
        System.setProperty("spring.datasource.initialization-mode", "always");
        
        // management.metrics.web.server.auto-time-requests was renamed
        System.setProperty("management.metrics.web.server.auto-time-requests", "true");
    }

    /**
     * BREAKING CHANGE: Using deprecated Spring Security configuration
     * antMatchers() was deprecated and replaced with requestMatchers() in Spring Security 6.0
     */
    public void configureLegacySecurity(HttpSecurity http) throws Exception {
        // antMatchers() is deprecated in Spring Security 6.0 (Spring Boot 3.x)
        http.authorizeRequests()
            .antMatchers("/admin/**").hasRole("ADMIN")
            .antMatchers("/user/**").hasRole("USER")
            .anyRequest().authenticated();
    }

    /**
     * BREAKING CHANGE: Using deprecated actuator endpoints configuration
     * Some actuator properties were changed in Spring Boot 3.x.
     */
    public void configureLegacyActuator() {
        // These actuator properties were changed in Spring Boot 3.x:
        
        // management.endpoint.health.show-details was changed
        System.setProperty("management.endpoint.health.show-details", "when-authorized");
        
        // management.endpoints.web.exposure.include syntax may have changed
        System.setProperty("management.endpoints.web.exposure.include", "health,info,metrics");
    }

    /**
     * BREAKING CHANGE: Using deprecated Spring Data configuration
     * Some Spring Data properties and behaviors changed in Spring Boot 3.x.
     */
    public void configureLegacySpringData() {
        // These Spring Data configurations may not work in Spring Boot 3.x:
        
        // spring.jpa.hibernate.naming.physical-strategy was deprecated
        System.setProperty("spring.jpa.hibernate.naming.physical-strategy", 
            "org.hibernate.boot.model.naming.PhysicalNamingStrategyStandardImpl");
        
        // spring.data.web.pageable.default-page-size behavior may have changed
        System.setProperty("spring.data.web.pageable.default-page-size", "20");
    }

    /**
     * BREAKING CHANGE: Using deprecated logging configuration
     * Some logging properties were changed or removed in Spring Boot 3.x.
     */
    public void configureLegacyLogging() {
        // These logging properties may not work in Spring Boot 3.x:
        
        // logging.file was deprecated and replaced with logging.file.name
        System.setProperty("logging.file", "application.log");
        
        // logging.path was deprecated and replaced with logging.file.path
        System.setProperty("logging.path", "/var/log");
    }
}