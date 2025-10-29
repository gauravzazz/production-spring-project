package com.example.service;

import com.example.dto.PagedResponse;
import com.example.dto.UserProfile;
import com.example.exception.ResourceNotFoundException;
import com.example.exception.BadRequestException;
import com.example.model.Role;
import com.example.model.User;
import com.example.repository.RoleRepository;
import com.example.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Service class for User entity operations.
 * Handles user management business logic.
 */
@Service
@Transactional
public class UserService {

    private static final Logger logger = LoggerFactory.getLogger(UserService.class);

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    /**
     * Create a new user.
     * @param user the user to create
     * @return the created user
     */
    public User createUser(User user) {
        logger.info("Creating new user: {}", user.getUsername());

        // Check if username already exists
        if (userRepository.existsByUsername(user.getUsername())) {
            throw new BadRequestException("Username is already taken!");
        }

        // Check if email already exists
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new BadRequestException("Email is already in use!");
        }

        // Encode password
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        // Set default role if no roles provided
        if (user.getRoles() == null || user.getRoles().isEmpty()) {
            Role userRole = roleRepository.findByName("USER")
                    .orElseThrow(() -> new RuntimeException("Default USER role not found"));
            Set<Role> roles = new HashSet<>();
            roles.add(userRole);
            user.setRoles(roles);
        }

        // Set enabled to true by default
        if (user.getEnabled() == null) {
            user.setEnabled(true);
        }

        User savedUser = userRepository.save(user);
        logger.info("User created successfully with ID: {}", savedUser.getId());
        return savedUser;
    }

    /**
     * Update an existing user.
     * @param id the user ID
     * @param userDetails the updated user details
     * @return the updated user
     */
    public User updateUser(Long id, User userDetails) {
        logger.info("Updating user with ID: {}", id);

        User user = getUserById(id);

        // Update fields
        if (userDetails.getFirstName() != null) {
            user.setFirstName(userDetails.getFirstName());
        }
        if (userDetails.getLastName() != null) {
            user.setLastName(userDetails.getLastName());
        }
        if (userDetails.getEmail() != null && !userDetails.getEmail().equals(user.getEmail())) {
            if (userRepository.existsByEmail(userDetails.getEmail())) {
                throw new BadRequestException("Email is already in use!");
            }
            user.setEmail(userDetails.getEmail());
        }
        if (userDetails.getEnabled() != null) {
            user.setEnabled(userDetails.getEnabled());
        }

        User updatedUser = userRepository.save(user);
        logger.info("User updated successfully: {}", updatedUser.getUsername());
        return updatedUser;
    }

    /**
     * Get user by ID.
     * @param id the user ID
     * @return the user
     */
    @Transactional(readOnly = true)
    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));
    }

    /**
     * Get user by username.
     * @param username the username
     * @return the user
     */
    @Transactional(readOnly = true)
    public User getUserByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User", "username", username));
    }

    /**
     * Get user by email.
     * @param email the email
     * @return the user
     */
    @Transactional(readOnly = true)
    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", email));
    }

    /**
     * Get all users with pagination.
     * @param pageable pagination information
     * @return page of users
     */
    @Transactional(readOnly = true)
    public Page<User> getAllUsers(Pageable pageable) {
        return userRepository.findAll(pageable);
    }

    /**
     * Search users by term.
     * @param searchTerm the search term
     * @param pageable pagination information
     * @return page of matching users
     */
    @Transactional(readOnly = true)
    public Page<User> searchUsers(String searchTerm, Pageable pageable) {
        return userRepository.searchUsers(searchTerm, pageable);
    }

    /**
     * Get users by role.
     * @param roleName the role name
     * @return list of users with the specified role
     */
    @Transactional(readOnly = true)
    public List<User> getUsersByRole(String roleName) {
        return userRepository.findByRoleName(roleName);
    }

    /**
     * Delete user by ID.
     * @param id the user ID
     */
    public void deleteUser(Long id) {
        logger.info("Deleting user with ID: {}", id);

        User user = getUserById(id);
        userRepository.delete(user);
        
        logger.info("User deleted successfully: {}", user.getUsername());
    }

    /**
     * Change user password.
     * @param id the user ID
     * @param newPassword the new password
     */
    public void changePassword(Long id, String newPassword) {
        logger.info("Changing password for user ID: {}", id);

        User user = getUserById(id);
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        
        logger.info("Password changed successfully for user: {}", user.getUsername());
    }

    /**
     * Enable or disable user.
     * @param id the user ID
     * @param enabled the enabled status
     */
    public void setUserEnabled(Long id, boolean enabled) {
        logger.info("Setting user {} enabled status to: {}", id, enabled);

        User user = getUserById(id);
        user.setEnabled(enabled);
        userRepository.save(user);
        
        logger.info("User enabled status updated: {}", user.getUsername());
    }

    /**
     * Add role to user.
     * @param userId the user ID
     * @param roleName the role name
     */
    public void addRoleToUser(Long userId, String roleName) {
        logger.info("Adding role {} to user {}", roleName, userId);

        User user = getUserById(userId);
        Role role = roleRepository.findByName(roleName)
                .orElseThrow(() -> new ResourceNotFoundException("Role", "name", roleName));

        user.getRoles().add(role);
        userRepository.save(user);
        
        logger.info("Role {} added to user {}", roleName, user.getUsername());
    }

    /**
     * Remove role from user.
     * @param userId the user ID
     * @param roleName the role name
     */
    public void removeRoleFromUser(Long userId, String roleName) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
        
        Role role = roleRepository.findByName(roleName)
                .orElseThrow(() -> new ResourceNotFoundException("Role", "name", roleName));
        
        if (!user.getRoles().contains(role)) {
            throw new BadRequestException("User does not have this role");
        }
        
        user.getRoles().remove(role);
        userRepository.save(user);
        
        logger.info("Removed role {} from user: {}", roleName, user.getUsername());
    }

    /**
     * Update user's last login time.
     * @param username the username
     */
    public void updateLastLogin(String username) {
        Optional<User> userOptional = userRepository.findByUsername(username);
        if (userOptional.isPresent()) {
            userRepository.updateLastLogin(userOptional.get().getId(), LocalDateTime.now());
        }
    }

    /**
     * Get user statistics.
     * @return user statistics
     */
    @Transactional(readOnly = true)
    public UserStats getUserStats() {
        long totalUsers = userRepository.count();
        long enabledUsers = userRepository.countByEnabled(true);
        long disabledUsers = userRepository.countByEnabled(false);

        return new UserStats(totalUsers, enabledUsers, disabledUsers);
    }

    public void updateLastLoginTime(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
        
        // Update the updatedAt field instead since there's no lastLoginAt field
        user.setUpdatedAt(LocalDateTime.now());
        userRepository.save(user);
        
        logger.info("Updated last login time for user: {}", user.getUsername());
    }

    public UserProfile getUserProfile(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User", "username", username));
        
        Set<String> roleNames = user.getRoles().stream()
                .map(Role::getName)
                .collect(Collectors.toSet());
        
        return new UserProfile(
                user.getId(),
                user.getUsername(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getCreatedAt().atZone(java.time.ZoneId.systemDefault()).toInstant(),
                roleNames
        );
    }

    public PagedResponse<UserProfile> getAllUsers(int page, int size) {
        validatePageNumberAndSize(page, size);

        Pageable pageable = PageRequest.of(page, size, Sort.Direction.DESC, "createdAt");
        Page<User> users = userRepository.findAll(pageable);

        List<UserProfile> userProfiles = users.getContent().stream()
                .map(user -> {
                    Set<String> roleNames = user.getRoles().stream()
                            .map(Role::getName)
                            .collect(Collectors.toSet());
                    
                    return new UserProfile(
                            user.getId(),
                            user.getUsername(),
                            user.getFirstName(),
                            user.getLastName(),
                            user.getEmail(),
                            user.getCreatedAt().atZone(java.time.ZoneId.systemDefault()).toInstant(),
                            roleNames
                    );
                })
                .collect(Collectors.toList());

        return new PagedResponse<>(userProfiles, users.getNumber(), users.getSize(),
                users.getTotalElements(), users.getTotalPages(), users.isLast());
    }

    public void assignRoleToUser(Long userId, String roleName) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
        
        Role role = roleRepository.findByName(roleName)
                .orElseThrow(() -> new ResourceNotFoundException("Role", "name", roleName));
        
        if (user.getRoles().contains(role)) {
            throw new BadRequestException("User already has this role");
        }
        
        user.getRoles().add(role);
        userRepository.save(user);
        
        logger.info("Assigned role {} to user: {}", roleName, user.getUsername());
    }

    @Transactional(readOnly = true)
    public boolean existsByUsername(String username) {
        return userRepository.existsByUsername(username);
    }

    @Transactional(readOnly = true)
    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    private void validatePageNumberAndSize(int page, int size) {
        if (page < 0) {
            throw new BadRequestException("Page number cannot be less than zero.");
        }

        if (size <= 0) {
            throw new BadRequestException("Size number cannot be less than or equal to zero.");
        }

        if (size > 50) {
            throw new BadRequestException("Page size must not be greater than 50");
        }
    }

    /**
     * Inner class for user statistics.
     */
    public static class UserStats {
        private final long totalUsers;
        private final long enabledUsers;
        private final long disabledUsers;

        public UserStats(long totalUsers, long enabledUsers, long disabledUsers) {
            this.totalUsers = totalUsers;
            this.enabledUsers = enabledUsers;
            this.disabledUsers = disabledUsers;
        }

        public long getTotalUsers() { return totalUsers; }
        public long getEnabledUsers() { return enabledUsers; }
        public long getDisabledUsers() { return disabledUsers; }
    }
}