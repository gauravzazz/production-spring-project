package com.example.repository;

import com.example.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for User entity operations.
 * Demonstrates various Spring Data JPA features and custom queries.
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Find user by username.
     * @param username the username to search for
     * @return Optional containing the user if found
     */
    Optional<User> findByUsername(String username);

    /**
     * Find user by email.
     * @param email the email to search for
     * @return Optional containing the user if found
     */
    Optional<User> findByEmail(String email);

    /**
     * Find user by username or email.
     * @param username the username to search for
     * @param email the email to search for
     * @return Optional containing the user if found
     */
    Optional<User> findByUsernameOrEmail(String username, String email);

    /**
     * Check if username exists.
     * @param username the username to check
     * @return true if username exists, false otherwise
     */
    boolean existsByUsername(String username);

    /**
     * Check if email exists.
     * @param email the email to check
     * @return true if email exists, false otherwise
     */
    boolean existsByEmail(String email);

    /**
     * Find all enabled users.
     * @return list of enabled users
     */
    List<User> findByEnabledTrue();

    /**
     * Find users by role name.
     * @param roleName the role name to search for
     * @return list of users with the specified role
     */
    @Query("SELECT u FROM User u JOIN u.roles r WHERE r.name = :roleName")
    List<User> findByRoleName(@Param("roleName") String roleName);

    /**
     * Find users created after a specific date.
     * @param date the date to compare against
     * @param pageable pagination information
     * @return page of users created after the specified date
     */
    Page<User> findByCreatedAtAfter(LocalDateTime date, Pageable pageable);

    /**
     * Search users by username or email containing the search term.
     * @param searchTerm the term to search for
     * @param pageable pagination information
     * @return page of matching users
     */
    @Query("SELECT u FROM User u WHERE " +
           "LOWER(u.username) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(u.email) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(u.firstName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(u.lastName) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    Page<User> searchUsers(@Param("searchTerm") String searchTerm, Pageable pageable);

    /**
     * Count users by enabled status.
     * @param enabled the enabled status to count
     * @return count of users with the specified enabled status
     */
    long countByEnabled(Boolean enabled);

    /**
     * Update user's last login time.
     * @param userId the user ID
     * @param lastLogin the last login timestamp
     */
    @Modifying
    @Query("UPDATE User u SET u.updatedAt = :lastLogin WHERE u.id = :userId")
    void updateLastLogin(@Param("userId") Long userId, @Param("lastLogin") LocalDateTime lastLogin);

    /**
     * Find users with posts count greater than specified value.
     * @param postCount the minimum post count
     * @return list of users with more posts than specified
     */
    @Query("SELECT u FROM User u WHERE SIZE(u.posts) > :postCount")
    List<User> findUsersWithPostsGreaterThan(@Param("postCount") int postCount);

    /**
     * Find top users by post count.
     * @param limit the maximum number of users to return
     * @return list of top users by post count
     */
    @Query("SELECT u FROM User u ORDER BY SIZE(u.posts) DESC")
    List<User> findTopUsersByPostCount(Pageable pageable);
}