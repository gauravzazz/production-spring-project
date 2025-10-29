package com.example.repository;

import com.example.model.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Role entity operations.
 * Handles role-based access control functionality.
 */
@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {

    /**
     * Find role by name.
     * @param name the role name to search for
     * @return Optional containing the role if found
     */
    Optional<Role> findByName(String name);

    /**
     * Check if role name exists.
     * @param name the role name to check
     * @return true if role name exists, false otherwise
     */
    boolean existsByName(String name);

    /**
     * Find all roles ordered by name.
     * @return list of roles ordered by name
     */
    List<Role> findAllByOrderByNameAsc();

    /**
     * Find roles by user ID.
     * @param userId the user ID
     * @return list of roles assigned to the user
     */
    @Query("SELECT r FROM Role r JOIN r.users u WHERE u.id = :userId")
    List<Role> findByUserId(@Param("userId") Long userId);

    /**
     * Count users with a specific role.
     * @param roleName the role name
     * @return count of users with the specified role
     */
    @Query("SELECT COUNT(u) FROM User u JOIN u.roles r WHERE r.name = :roleName")
    long countUsersByRoleName(@Param("roleName") String roleName);
}