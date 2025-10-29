-- Initial data for testing and demonstration
-- This file will be executed on application startup

-- Insert roles
INSERT INTO roles (id, name, description, created_at, updated_at) VALUES 
(1, 'ADMIN', 'Administrator role with full access', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(2, 'USER', 'Regular user role', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(3, 'MODERATOR', 'Moderator role for content management', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Insert users
INSERT INTO users (id, username, email, password, first_name, last_name, enabled, created_at, updated_at) VALUES 
(1, 'admin', 'admin@example.com', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iYqiSfFVMLkxNvtDD.z2E1wnNZ8m', 'Admin', 'User', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(2, 'john_doe', 'john@example.com', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iYqiSfFVMLkxNvtDD.z2E1wnNZ8m', 'John', 'Doe', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(3, 'jane_smith', 'jane@example.com', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iYqiSfFVMLkxNvtDD.z2E1wnNZ8m', 'Jane', 'Smith', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(4, 'moderator', 'mod@example.com', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iYqiSfFVMLkxNvtDD.z2E1wnNZ8m', 'Mod', 'Erator', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Assign roles to users
INSERT INTO user_roles (user_id, role_id) VALUES 
(1, 1), -- admin has ADMIN role
(1, 2), -- admin also has USER role
(2, 2), -- john_doe has USER role
(3, 2), -- jane_smith has USER role
(4, 3), -- moderator has MODERATOR role
(4, 2); -- moderator also has USER role

-- Insert tags
INSERT INTO tags (id, name, description, color, created_at, updated_at) VALUES 
(1, 'Technology', 'Posts about technology and programming', '#007bff', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(2, 'Java', 'Java programming language related posts', '#f89820', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(3, 'Spring Boot', 'Spring Boot framework posts', '#6db33f', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(4, 'Tutorial', 'Educational and tutorial content', '#28a745', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(5, 'News', 'Latest news and updates', '#dc3545', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Insert posts
INSERT INTO posts (id, title, content, summary, published, view_count, author_id, created_at, updated_at) VALUES 
(1, 'Getting Started with Spring Boot', 'Spring Boot makes it easy to create stand-alone, production-grade Spring based Applications that you can "just run". This comprehensive guide will walk you through the basics of Spring Boot development...', 'A comprehensive guide to Spring Boot development for beginners', true, 150, 2, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(2, 'Java 8 to Java 17 Migration Guide', 'Migrating from Java 8 to Java 17 can seem daunting, but with the right approach, it can be smooth and beneficial. This post covers all the important changes and migration strategies...', 'Complete guide for migrating Java applications from version 8 to 17', true, 89, 3, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(3, 'Best Practices for REST API Design', 'Designing RESTful APIs requires careful consideration of various factors including resource naming, HTTP methods, status codes, and error handling. Here are the industry best practices...', 'Industry best practices for designing RESTful APIs', true, 234, 2, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(4, 'Introduction to Microservices Architecture', 'Microservices architecture has become increasingly popular for building scalable and maintainable applications. This post explores the fundamentals of microservices...', 'Understanding the basics of microservices architecture', false, 0, 3, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Associate posts with tags
INSERT INTO post_tags (post_id, tag_id) VALUES 
(1, 1), (1, 2), (1, 3), (1, 4), -- Spring Boot post has Technology, Java, Spring Boot, Tutorial tags
(2, 1), (2, 2), (2, 4), -- Java migration post has Technology, Java, Tutorial tags
(3, 1), (3, 4), -- REST API post has Technology, Tutorial tags
(4, 1), (4, 4); -- Microservices post has Technology, Tutorial tags

-- Insert comments
INSERT INTO comments (id, content, approved, post_id, author_id, parent_id, created_at, updated_at) VALUES 
(1, 'Great tutorial! This really helped me understand Spring Boot basics.', true, 1, 3, NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(2, 'Thanks for sharing this comprehensive guide. The examples are very clear.', true, 1, 4, NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(3, 'I agree! The step-by-step approach makes it easy to follow.', true, 1, 2, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(4, 'Very informative post about Java migration. Saved me a lot of research time.', true, 2, 2, NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(5, 'The REST API best practices are spot on. Will definitely implement these in my project.', true, 3, 3, NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(6, 'Could you add more examples for error handling?', false, 3, 4, NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);