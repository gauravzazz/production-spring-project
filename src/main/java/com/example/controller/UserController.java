package com.example.controller;

import com.example.dto.ApiResponse;
import com.example.dto.PagedResponse;
import com.example.dto.UserProfile;
import com.example.dto.UserSummary;
import com.example.security.CurrentUser;
import com.example.security.UserPrincipal;
import com.example.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for user management.
 */
@RestController
@RequestMapping("/api/users")
public class UserController {

    private static final Logger logger = LoggerFactory.getLogger(UserController.class);

    @Autowired
    private UserService userService;

    @GetMapping("/me")
    @PreAuthorize("hasRole('USER')")
    public UserSummary getCurrentUser(@CurrentUser UserPrincipal currentUser) {
        return new UserSummary(currentUser.getId(), currentUser.getUsername(), 
                              currentUser.getFirstName(), currentUser.getLastName());
    }

    @GetMapping("/me/profile")
    @PreAuthorize("hasRole('USER')")
    public UserProfile getCurrentUserProfile(@CurrentUser UserPrincipal currentUser) {
        return userService.getUserProfile(currentUser.getUsername());
    }

    @GetMapping("/{username}")
    public UserProfile getUserProfile(@PathVariable(value = "username") String username) {
        return userService.getUserProfile(username);
    }

    @GetMapping("/{username}/availability")
    public ResponseEntity<?> checkUsernameAvailability(@PathVariable(value = "username") String username) {
        Boolean isAvailable = !userService.existsByUsername(username);
        return ResponseEntity.ok(new ApiResponse(isAvailable, 
                isAvailable ? "Username is available" : "Username is already taken"));
    }

    @GetMapping("/checkEmailAvailability")
    public ResponseEntity<?> checkEmailAvailability(@RequestParam(value = "email") String email) {
        Boolean isAvailable = !userService.existsByEmail(email);
        return ResponseEntity.ok(new ApiResponse(isAvailable, 
                isAvailable ? "Email is available" : "Email is already in use"));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public PagedResponse<UserProfile> getAllUsers(
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size) {
        return userService.getAllUsers(page, size);
    }

    @DeleteMapping("/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deleteUser(@PathVariable Long userId,
                                       @CurrentUser UserPrincipal currentUser) {
        userService.deleteUser(userId);
        return ResponseEntity.ok(new ApiResponse(true, "User deleted successfully"));
    }

    @PostMapping("/{userId}/roles/{roleName}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> assignRoleToUser(@PathVariable Long userId,
                                             @PathVariable String roleName,
                                             @CurrentUser UserPrincipal currentUser) {
        userService.assignRoleToUser(userId, roleName);
        return ResponseEntity.ok(new ApiResponse(true, "Role assigned successfully"));
    }

    @DeleteMapping("/{userId}/roles/{roleName}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> removeRoleFromUser(@PathVariable Long userId,
                                               @PathVariable String roleName,
                                               @CurrentUser UserPrincipal currentUser) {
        userService.removeRoleFromUser(userId, roleName);
        return ResponseEntity.ok(new ApiResponse(true, "Role removed successfully"));
    }
}